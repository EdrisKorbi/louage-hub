package tn.louagehub.louage_hub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.louagehub.louage_hub.model.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

	@Query("""
			select vehicle from Vehicle vehicle
			join fetch vehicle.driver
			order by vehicle.plateNumber
			""")
	List<Vehicle> findAllWithDriver();
}
