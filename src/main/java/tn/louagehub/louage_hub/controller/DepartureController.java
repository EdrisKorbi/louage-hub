package tn.louagehub.louage_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.exception.QueueRuleException;
import tn.louagehub.louage_hub.service.DepartureService;

@Controller
@RequiredArgsConstructor
public class DepartureController {

	private final DepartureService departureService;

	@PostMapping("/departures/{id}/confirm")
	public String confirm(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		return act(id, redirectAttributes, () -> departureService.confirmDeparture(id),
				"The louage has left the station.");
	}

	@PostMapping("/departures/{id}/cancel")
	public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		return act(id, redirectAttributes, () -> departureService.cancelDeparture(id),
				"The departure was cancelled, and its seats were released.");
	}

	private String act(Long departureId, RedirectAttributes redirectAttributes, RouteAction action, String successMessage) {
		try {
			long routeId = action.run();
			redirectAttributes.addFlashAttribute("successMessage", successMessage);
			return "redirect:/routes/" + routeId;
		}
		catch (QueueRuleException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
			Long routeId = exception.getRouteId() != null
					? exception.getRouteId()
					: departureService.findRouteId(departureId);
			return "redirect:/routes/" + routeId;
		}
	}

	@FunctionalInterface
	private interface RouteAction {
		long run();
	}
}
