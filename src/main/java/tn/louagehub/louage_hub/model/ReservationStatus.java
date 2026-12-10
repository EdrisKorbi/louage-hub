package tn.louagehub.louage_hub.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReservationStatus {
	CONFIRMED("Confirmed"),
	CANCELLED("Cancelled");

	private final String label;
}
