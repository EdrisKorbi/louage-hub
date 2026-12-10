package tn.louagehub.louage_hub.service;

import java.util.List;

import tn.louagehub.louage_hub.dto.QueueEntryView;
import tn.louagehub.louage_hub.model.Route;

public interface RouteService {

	long count();

	Route findById(Long id);

	List<QueueEntryView> findActiveQueue(Long routeId);
}
