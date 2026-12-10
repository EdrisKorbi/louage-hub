package tn.louagehub.louage_hub.dto;

import tn.louagehub.louage_hub.model.DepartureStatus;

public record DepartureReservationView(
		Long id,
		Long routeId,
		String originCity,
		String destinationCity,
		String plateNumber,
		String driverName,
		int seatCapacity,
		long confirmedSeats,
		DepartureStatus status) {

	public long freeSeats() {
		return seatCapacity - confirmedSeats;
	}

	public boolean acceptingSeats() {
		return status == DepartureStatus.QUEUED && freeSeats() > 0;
	}
}
