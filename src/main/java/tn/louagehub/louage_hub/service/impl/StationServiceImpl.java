package tn.louagehub.louage_hub.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.exception.ResourceNotFoundException;
import tn.louagehub.louage_hub.model.Route;
import tn.louagehub.louage_hub.model.Station;
import tn.louagehub.louage_hub.repository.RouteRepository;
import tn.louagehub.louage_hub.repository.StationRepository;
import tn.louagehub.louage_hub.service.StationService;

@Service
@RequiredArgsConstructor
public class StationServiceImpl implements StationService {

	private final StationRepository stationRepository;
	private final RouteRepository routeRepository;

	@Override
	@Transactional(readOnly = true)
	public List<Station> findAll() {
		return stationRepository.findAllByOrderByCityAscNameAsc();
	}

	@Override
	@Transactional(readOnly = true)
	public Station findById(Long id) {
		return stationRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("No station found with id " + id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<Route> findRoutesFrom(Long stationId) {
		findById(stationId);
		return routeRepository.findByOriginIdWithDestination(stationId);
	}
}
