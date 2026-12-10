package tn.louagehub.louage_hub.service;

import java.util.List;

import tn.louagehub.louage_hub.model.Route;
import tn.louagehub.louage_hub.model.Station;

public interface StationService {

	List<Station> findAll();

	Station findById(Long id);

	List<Route> findRoutesFrom(Long stationId);
}
