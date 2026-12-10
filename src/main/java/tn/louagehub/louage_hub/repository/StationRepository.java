package tn.louagehub.louage_hub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.louagehub.louage_hub.model.Station;

public interface StationRepository extends JpaRepository<Station, Long> {

	List<Station> findAllByOrderByCityAscNameAsc();
}
