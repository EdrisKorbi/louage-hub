package tn.louagehub.louage_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.service.RouteService;
import tn.louagehub.louage_hub.service.StationService;

@Controller
@RequiredArgsConstructor
public class HomeController {

	private final StationService stationService;
	private final RouteService routeService;

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("tagline", "A louage leaves when it is full. See the queue and reserve a seat.");
		model.addAttribute("stations", stationService.findAll());
		model.addAttribute("routeCount", routeService.count());
		return "index";
	}
}
