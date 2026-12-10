package tn.louagehub.louage_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.service.StationService;

@Controller
@RequestMapping("/stations")
@RequiredArgsConstructor
public class StationController {

	private final StationService stationService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("stations", stationService.findAll());
		return "stations/list";
	}

	@GetMapping("/{id}")
	public String detail(@PathVariable Long id, Model model) {
		model.addAttribute("station", stationService.findById(id));
		model.addAttribute("routes", stationService.findRoutesFrom(id));
		return "stations/detail";
	}
}
