package tn.louagehub.louage_hub.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.louagehub.louage_hub.dto.QueueEntryView;
import tn.louagehub.louage_hub.exception.ResourceNotFoundException;
import tn.louagehub.louage_hub.model.Departure;
import tn.louagehub.louage_hub.model.DepartureStatus;
import tn.louagehub.louage_hub.model.Driver;
import tn.louagehub.louage_hub.model.ReservationStatus;
import tn.louagehub.louage_hub.model.Route;
import tn.louagehub.louage_hub.model.Vehicle;
import tn.louagehub.louage_hub.repository.DepartureRepository;
import tn.louagehub.louage_hub.repository.ReservationRepository;
import tn.louagehub.louage_hub.repository.RouteRepository;

@ExtendWith(MockitoExtension.class)
class RouteServiceImplTest {

	@Mock
	private RouteRepository routeRepository;

	@Mock
	private DepartureRepository departureRepository;

	@Mock
	private ReservationRepository reservationRepository;

	@InjectMocks
	private RouteServiceImpl routeService;

	@Test
	void findActiveQueueNumbersRowsInRepositoryOrderAndCountsConfirmedSeats() {
		Route route = new Route();
		route.setId(1L);
		when(routeRepository.findByIdWithStations(1L)).thenReturn(Optional.of(route));

		Departure first = departure(10L, "184 TN 2345", "Mohamed Ben Ali");
		Departure second = departure(11L, "217 TN 1180", "Salma Trabelsi");
		when(departureRepository.findActiveByRoute(route, List.of(DepartureStatus.QUEUED, DepartureStatus.BOARDING)))
				.thenReturn(List.of(first, second));
		when(reservationRepository.countByDepartureIdAndStatus(10L, ReservationStatus.CONFIRMED)).thenReturn(2L);
		when(reservationRepository.countByDepartureIdAndStatus(11L, ReservationStatus.CONFIRMED)).thenReturn(0L);

		List<QueueEntryView> queue = routeService.findActiveQueue(1L);

		assertThat(queue).hasSize(2);
		assertThat(queue.get(0).position()).isEqualTo(1);
		assertThat(queue.get(0).plateNumber()).isEqualTo("184 TN 2345");
		assertThat(queue.get(0).confirmedSeats()).isEqualTo(2);
		assertThat(queue.get(1).position()).isEqualTo(2);
		assertThat(queue.get(1).confirmedSeats()).isZero();
	}

	@Test
	void findByIdRejectsAnUnknownRoute() {
		when(routeRepository.findByIdWithStations(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> routeService.findById(99L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("No route found with id 99");
	}

	private Departure departure(Long id, String plateNumber, String driverName) {
		Driver driver = new Driver();
		driver.setFullName(driverName);
		Vehicle vehicle = new Vehicle();
		vehicle.setPlateNumber(plateNumber);
		vehicle.setSeatCapacity(8);
		vehicle.setDriver(driver);
		Departure departure = new Departure();
		departure.setId(id);
		departure.setVehicle(vehicle);
		departure.setStatus(DepartureStatus.QUEUED);
		departure.setJoinedAt(LocalDateTime.now());
		return departure;
	}
}
