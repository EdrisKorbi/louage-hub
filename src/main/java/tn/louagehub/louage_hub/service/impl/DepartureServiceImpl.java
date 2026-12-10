package tn.louagehub.louage_hub.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.dto.VehicleOption;
import tn.louagehub.louage_hub.exception.QueueRuleException;
import tn.louagehub.louage_hub.exception.ResourceNotFoundException;
import tn.louagehub.louage_hub.model.Departure;
import tn.louagehub.louage_hub.model.DepartureStatus;
import tn.louagehub.louage_hub.model.Reservation;
import tn.louagehub.louage_hub.model.ReservationStatus;
import tn.louagehub.louage_hub.model.Route;
import tn.louagehub.louage_hub.model.Vehicle;
import tn.louagehub.louage_hub.repository.DepartureRepository;
import tn.louagehub.louage_hub.repository.ReservationRepository;
import tn.louagehub.louage_hub.repository.RouteRepository;
import tn.louagehub.louage_hub.repository.VehicleRepository;
import tn.louagehub.louage_hub.service.DepartureService;

@Service
@RequiredArgsConstructor
public class DepartureServiceImpl implements DepartureService {

	private static final List<DepartureStatus> ACTIVE_STATUSES = List.of(
			DepartureStatus.QUEUED,
			DepartureStatus.BOARDING);

	private final RouteRepository routeRepository;
	private final VehicleRepository vehicleRepository;
	private final DepartureRepository departureRepository;
	private final ReservationRepository reservationRepository;

	@Override
	@Transactional
	public long joinQueue(Long routeId, Long vehicleId) {
		Route route = routeRepository.findById(routeId)
				.orElseThrow(() -> new ResourceNotFoundException("No route found with id " + routeId));
		Vehicle vehicle = vehicleRepository.findById(vehicleId)
				.orElseThrow(() -> new ResourceNotFoundException("No vehicle found with id " + vehicleId));
		if (departureRepository.existsByVehicleIdAndStatusIn(vehicleId, ACTIVE_STATUSES)) {
			throw new QueueRuleException("This vehicle is already waiting on a route.", routeId);
		}

		Departure departure = new Departure();
		departure.setRoute(route);
		departure.setVehicle(vehicle);
		departure.setStatus(DepartureStatus.QUEUED);
		departure.setJoinedAt(LocalDateTime.now());
		departureRepository.save(departure);
		return routeId;
	}

	@Override
	@Transactional
	public long confirmDeparture(Long departureId) {
		Departure departure = lockDeparture(departureId);
		Long routeId = departure.getRoute().getId();
		if (departure.getStatus() != DepartureStatus.BOARDING) {
			throw new QueueRuleException("A louage can leave only after it is full.", routeId);
		}
		departure.setStatus(DepartureStatus.DEPARTED);
		departure.setDepartedAt(LocalDateTime.now());
		return routeId;
	}

	@Override
	@Transactional
	public long cancelDeparture(Long departureId) {
		Departure departure = lockDeparture(departureId);
		Long routeId = departure.getRoute().getId();
		if (departure.getStatus() != DepartureStatus.QUEUED
				&& departure.getStatus() != DepartureStatus.BOARDING) {
			throw new QueueRuleException("This departure can no longer be cancelled.", routeId);
		}
		List<Reservation> seats = reservationRepository.findByDepartureIdAndStatus(
				departureId,
				ReservationStatus.CONFIRMED);
		for (Reservation seat : seats) {
			seat.setStatus(ReservationStatus.CANCELLED);
		}
		departure.setStatus(DepartureStatus.CANCELLED);
		return routeId;
	}

	@Override
	@Transactional(readOnly = true)
	public long findRouteId(Long departureId) {
		Departure departure = departureRepository.findById(departureId)
				.orElseThrow(() -> new ResourceNotFoundException("No departure found with id " + departureId));
		return departure.getRoute().getId();
	}

	@Override
	@Transactional(readOnly = true)
	public List<VehicleOption> findAvailableVehicles() {
		List<Long> busyVehicleIds = departureRepository.findVehicleIdsByStatusIn(ACTIVE_STATUSES);
		return vehicleRepository.findAllWithDriver().stream()
				.filter(vehicle -> !busyVehicleIds.contains(vehicle.getId()))
				.map(vehicle -> new VehicleOption(
						vehicle.getId(),
						vehicle.getPlateNumber(),
						vehicle.getDriver().getFullName()))
				.toList();
	}

	private Departure lockDeparture(Long departureId) {
		return departureRepository.findByIdForUpdate(departureId)
				.orElseThrow(() -> new ResourceNotFoundException("No departure found with id " + departureId));
	}
}
