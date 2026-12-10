package tn.louagehub.louage_hub.service;

import tn.louagehub.louage_hub.dto.DepartureReservationView;
import tn.louagehub.louage_hub.dto.ReservationDetailView;
import tn.louagehub.louage_hub.dto.ReserveOutcome;

public interface ReservationService {

	DepartureReservationView findDepartureForReservation(Long departureId);

	ReserveOutcome reserve(Long departureId, String passengerName, String phone);

	ReservationDetailView findDetail(Long reservationId);

	boolean cancel(Long reservationId, String phone);
}
