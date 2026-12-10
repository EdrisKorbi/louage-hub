package tn.louagehub.louage_hub.dto;

import java.time.LocalDateTime;

import tn.louagehub.louage_hub.model.DepartureStatus;

public record QueueEntryView(
		int position,
		Long departureId,
		String plateNumber,
		String driverName,
		int seatCapacity,
		long confirmedSeats,
		DepartureStatus status,
		LocalDateTime joinedAt) {
}
