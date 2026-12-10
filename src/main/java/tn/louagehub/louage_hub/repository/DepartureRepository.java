package tn.louagehub.louage_hub.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.louagehub.louage_hub.model.Departure;
import tn.louagehub.louage_hub.model.DepartureStatus;
import tn.louagehub.louage_hub.model.Route;

public interface DepartureRepository extends JpaRepository<Departure, Long> {

	@Query("""
			select departure from Departure departure
			join fetch departure.vehicle vehicle
			join fetch vehicle.driver
			where departure.route = :route
			  and departure.status in :statuses
			order by departure.joinedAt asc, departure.id asc
			""")
	List<Departure> findActiveByRoute(
			@Param("route") Route route,
			@Param("statuses") Collection<DepartureStatus> statuses);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select departure from Departure departure where departure.id = :id")
	Optional<Departure> findByIdForUpdate(@Param("id") Long id);

	@Query("""
			select departure from Departure departure
			join fetch departure.vehicle vehicle
			join fetch vehicle.driver
			join fetch departure.route route
			join fetch route.origin
			join fetch route.destination
			where departure.id = :id
			""")
	Optional<Departure> findByIdWithDetails(@Param("id") Long id);

	boolean existsByVehicleIdAndStatusIn(Long vehicleId, Collection<DepartureStatus> statuses);

	@Query("select departure.vehicle.id from Departure departure where departure.status in :statuses")
	List<Long> findVehicleIdsByStatusIn(@Param("statuses") Collection<DepartureStatus> statuses);
}
