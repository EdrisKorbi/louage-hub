package tn.louagehub.louage_hub.dto;

import tn.louagehub.louage_hub.model.DepartureStatus;
import tn.louagehub.louage_hub.model.ReservationStatus;

public record ReservationDetailView(
		Long id,
		String passengerName,
		String phone,
		ReservationStatus status,
		Long seatOrder,
		Integer queuePosition,
		String plateNumber,
		String driverName,
		int seatCapacity,
		String originCity,
		String destinationCity,
		Long routeId,
		Long departureId,
		DepartureStatus departureStatus) {

	public boolean cancellable() {
		return status == ReservationStatus.CONFIRMED
				&& (departureStatus == DepartureStatus.QUEUED || departureStatus == DepartureStatus.BOARDING);
	}
}
