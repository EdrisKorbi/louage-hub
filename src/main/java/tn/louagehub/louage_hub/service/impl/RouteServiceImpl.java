package tn.louagehub.louage_hub.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.dto.QueueEntryView;
import tn.louagehub.louage_hub.exception.ResourceNotFoundException;
import tn.louagehub.louage_hub.model.Departure;
import tn.louagehub.louage_hub.model.DepartureStatus;
import tn.louagehub.louage_hub.model.ReservationStatus;
import tn.louagehub.louage_hub.model.Route;
import tn.louagehub.louage_hub.repository.DepartureRepository;
import tn.louagehub.louage_hub.repository.ReservationRepository;
import tn.louagehub.louage_hub.repository.RouteRepository;
import tn.louagehub.louage_hub.service.RouteService;

@Service
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService {

	private static final List<DepartureStatus> ACTIVE_STATUSES = List.of(
			DepartureStatus.QUEUED,
			DepartureStatus.BOARDING);

	private final RouteRepository routeRepository;
	private final DepartureRepository departureRepository;
	private final ReservationRepository reservationRepository;

	@Override
	@Transactional(readOnly = true)
	public long count() {
		return routeRepository.count();
	}

	@Override
	@Transactional(readOnly = true)
	public Route findById(Long id) {
		return routeRepository.findByIdWithStations(id)
				.orElseThrow(() -> new ResourceNotFoundException("No route found with id " + id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<QueueEntryView> findActiveQueue(Long routeId) {
		Route route = findById(routeId);
		List<Departure> departures = departureRepository.findActiveByRoute(route, ACTIVE_STATUSES);
		List<QueueEntryView> queue = new ArrayList<>();
		int position = 1;
		for (Departure departure : departures) {
			long confirmedSeats = reservationRepository.countByDepartureIdAndStatus(
					departure.getId(),
					ReservationStatus.CONFIRMED);
			queue.add(new QueueEntryView(
					position,
					departure.getId(),
					departure.getVehicle().getPlateNumber(),
					departure.getVehicle().getDriver().getFullName(),
					departure.getVehicle().getSeatCapacity(),
					confirmedSeats,
					departure.getStatus(),
					departure.getJoinedAt()));
			position++;
		}
		return queue;
	}
}
