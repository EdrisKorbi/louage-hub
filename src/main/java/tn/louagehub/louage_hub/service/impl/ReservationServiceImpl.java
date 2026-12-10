package tn.louagehub.louage_hub.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.dto.DepartureReservationView;
import tn.louagehub.louage_hub.dto.ReservationDetailView;
import tn.louagehub.louage_hub.dto.ReserveOutcome;
import tn.louagehub.louage_hub.exception.QueueRuleException;
import tn.louagehub.louage_hub.exception.ResourceNotFoundException;
import tn.louagehub.louage_hub.model.Departure;
import tn.louagehub.louage_hub.model.DepartureStatus;
import tn.louagehub.louage_hub.model.Reservation;
import tn.louagehub.louage_hub.model.ReservationStatus;
import tn.louagehub.louage_hub.repository.DepartureRepository;
import tn.louagehub.louage_hub.repository.ReservationRepository;
import tn.louagehub.louage_hub.service.ReservationService;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

	private static final List<DepartureStatus> ACTIVE_STATUSES = List.of(
			DepartureStatus.QUEUED,
			DepartureStatus.BOARDING);

	private final DepartureRepository departureRepository;
	private final ReservationRepository reservationRepository;

	@Override
	@Transactional(readOnly = true)
	public DepartureReservationView findDepartureForReservation(Long departureId) {
		Departure departure = departureRepository.findByIdWithDetails(departureId)
				.orElseThrow(() -> new ResourceNotFoundException("No departure found with id " + departureId));
		long confirmedSeats = reservationRepository.countByDepartureIdAndStatus(
				departureId,
				ReservationStatus.CONFIRMED);
		return toDepartureView(departure, confirmedSeats);
	}

	@Override
	@Transactional
	public ReserveOutcome reserve(Long departureId, String passengerName, String phone) {
		// Lock the row so two passengers cannot both take the last seat.
		Departure departure = lockDeparture(departureId);
		Long routeId = departure.getRoute().getId();
		if (departure.getStatus() != DepartureStatus.QUEUED) {
			throw new QueueRuleException("This louage is not accepting seats.", routeId);
		}

		int capacity = departure.getVehicle().getSeatCapacity();
		long confirmed = reservationRepository.countByDepartureIdAndStatus(
				departureId,
				ReservationStatus.CONFIRMED);
		if (confirmed >= capacity) {
			throw new QueueRuleException("This louage is already full.", routeId);
		}

		Reservation reservation = new Reservation();
		reservation.setDeparture(departure);
		reservation.setPassengerName(passengerName.trim());
		reservation.setPhone(phone.trim());
		reservation.setStatus(ReservationStatus.CONFIRMED);
		reservationRepository.save(reservation);

		boolean nowBoarding = confirmed + 1 >= capacity;
		if (nowBoarding) {
			departure.setStatus(DepartureStatus.BOARDING);
		}
		return new ReserveOutcome(reservation.getId(), nowBoarding, confirmed + 1);
	}

	@Override
	@Transactional(readOnly = true)
	public ReservationDetailView findDetail(Long reservationId) {
		Reservation reservation = reservationRepository.findByIdWithDetails(reservationId)
				.orElseThrow(() -> new ResourceNotFoundException("No reservation found with id " + reservationId));
		Departure departure = reservation.getDeparture();
		Long seatOrder = null;
		if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
			seatOrder = reservationRepository.countSeatOrder(
					departure.getId(),
					ReservationStatus.CONFIRMED,
					reservation.getCreatedAt(),
					reservation.getId());
		}
		return new ReservationDetailView(
				reservation.getId(),
				reservation.getPassengerName(),
				reservation.getPhone(),
				reservation.getStatus(),
				seatOrder,
				queuePosition(departure),
				departure.getVehicle().getPlateNumber(),
				departure.getVehicle().getDriver().getFullName(),
				departure.getVehicle().getSeatCapacity(),
				departure.getRoute().getOrigin().getCity(),
				departure.getRoute().getDestination().getCity(),
				departure.getRoute().getId(),
				departure.getId(),
				departure.getStatus());
	}

	@Override
	@Transactional
	public boolean cancel(Long reservationId, String phone) {
		Reservation reservation = reservationRepository.findById(reservationId)
				.orElseThrow(() -> new ResourceNotFoundException("No reservation found with id " + reservationId));
		Departure departure = lockDeparture(reservation.getDeparture().getId());
		Long routeId = departure.getRoute().getId();
		if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
			throw new QueueRuleException("This reservation is already cancelled.", routeId);
		}
		if (!reservation.getPhone().equals(phone.trim())) {
			throw new QueueRuleException("That phone number does not match this reservation.", routeId);
		}
		if (departure.getStatus() != DepartureStatus.QUEUED && departure.getStatus() != DepartureStatus.BOARDING) {
			throw new QueueRuleException("This reservation can no longer be cancelled.", routeId);
		}

		long confirmed = reservationRepository.countByDepartureIdAndStatus(
				departure.getId(),
				ReservationStatus.CONFIRMED);
		reservation.setStatus(ReservationStatus.CANCELLED);
		if (departure.getStatus() == DepartureStatus.BOARDING
				&& confirmed - 1 < departure.getVehicle().getSeatCapacity()) {
			departure.setStatus(DepartureStatus.QUEUED);
			return true;
		}
		return false;
	}

	private Departure lockDeparture(Long departureId) {
		return departureRepository.findByIdForUpdate(departureId)
				.orElseThrow(() -> new ResourceNotFoundException("No departure found with id " + departureId));
	}

	private DepartureReservationView toDepartureView(Departure departure, long confirmedSeats) {
		return new DepartureReservationView(
				departure.getId(),
				departure.getRoute().getId(),
				departure.getRoute().getOrigin().getCity(),
				departure.getRoute().getDestination().getCity(),
				departure.getVehicle().getPlateNumber(),
				departure.getVehicle().getDriver().getFullName(),
				departure.getVehicle().getSeatCapacity(),
				confirmedSeats,
				departure.getStatus());
	}

	private Integer queuePosition(Departure departure) {
		if (departure.getStatus() != DepartureStatus.QUEUED && departure.getStatus() != DepartureStatus.BOARDING) {
			return null;
		}
		List<Departure> active = departureRepository.findActiveByRoute(departure.getRoute(), ACTIVE_STATUSES);
		for (int index = 0; index < active.size(); index++) {
			if (active.get(index).getId().equals(departure.getId())) {
				return index + 1;
			}
		}
		return null;
	}
}
