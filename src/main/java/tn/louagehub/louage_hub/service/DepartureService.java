package tn.louagehub.louage_hub.service;

import java.util.List;

import tn.louagehub.louage_hub.dto.VehicleOption;

public interface DepartureService {

	long joinQueue(Long routeId, Long vehicleId);

	long confirmDeparture(Long departureId);

	long cancelDeparture(Long departureId);

	long findRouteId(Long departureId);

	List<VehicleOption> findAvailableVehicles();
}
