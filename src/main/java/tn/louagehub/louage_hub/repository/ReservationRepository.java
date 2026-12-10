package tn.louagehub.louage_hub.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.louagehub.louage_hub.model.Reservation;
import tn.louagehub.louage_hub.model.ReservationStatus;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

	long countByDepartureIdAndStatus(Long departureId, ReservationStatus status);

	List<Reservation> findByDepartureIdAndStatus(Long departureId, ReservationStatus status);

	@Query("""
			select reservation from Reservation reservation
			join fetch reservation.departure departure
			join fetch departure.vehicle vehicle
			join fetch vehicle.driver
			join fetch departure.route route
			join fetch route.origin
			join fetch route.destination
			where reservation.id = :id
			""")
	Optional<Reservation> findByIdWithDetails(@Param("id") Long id);

	@Query("""
			select count(reservation) from Reservation reservation
			where reservation.departure.id = :departureId
			  and reservation.status = :status
			  and (reservation.createdAt < :createdAt
			       or (reservation.createdAt = :createdAt and reservation.id <= :id))
			""")
	long countSeatOrder(
			@Param("departureId") Long departureId,
			@Param("status") ReservationStatus status,
			@Param("createdAt") LocalDateTime createdAt,
			@Param("id") Long id);
}
