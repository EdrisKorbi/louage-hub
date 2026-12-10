package tn.louagehub.louage_hub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.louagehub.louage_hub.model.Driver;

public interface DriverRepository extends JpaRepository<Driver, Long> {
}
