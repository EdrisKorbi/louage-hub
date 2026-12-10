package tn.louagehub.louage_hub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.louagehub.louage_hub.model.Route;

public interface RouteRepository extends JpaRepository<Route, Long> {

	@Query("""
			select route from Route route
			join fetch route.origin
			join fetch route.destination
			where route.id = :id
			""")
	Optional<Route> findByIdWithStations(@Param("id") Long id);

	@Query("""
			select route from Route route
			join fetch route.destination
			where route.origin.id = :originId
			order by route.destination.city, route.destination.name
			""")
	List<Route> findByOriginIdWithDestination(@Param("originId") Long originId);
}
