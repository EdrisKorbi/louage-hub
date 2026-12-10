package tn.louagehub.louage_hub.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DepartureStatus {
	QUEUED("Waiting"),
	BOARDING("Full, boarding"),
	DEPARTED("Departed"),
	CANCELLED("Cancelled");

	private final String label;
}
