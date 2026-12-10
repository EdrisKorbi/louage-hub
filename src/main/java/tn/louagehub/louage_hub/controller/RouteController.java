package tn.louagehub.louage_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.dto.JoinQueueForm;
import tn.louagehub.louage_hub.exception.QueueRuleException;
import tn.louagehub.louage_hub.service.DepartureService;
import tn.louagehub.louage_hub.service.RouteService;

@Controller
@RequestMapping("/routes")
@RequiredArgsConstructor
public class RouteController {

	private final RouteService routeService;
	private final DepartureService departureService;

	@GetMapping("/{id}")
	public String detail(@PathVariable Long id, Model model) {
		return show(id, model);
	}

	@PostMapping("/{id}/departures")
	public String join(
			@PathVariable Long id,
			@Valid @ModelAttribute("joinQueueForm") JoinQueueForm form,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return show(id, model);
		}
		try {
			departureService.joinQueue(id, form.getVehicleId());
		}
		catch (QueueRuleException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
			return "redirect:/routes/" + id;
		}
		redirectAttributes.addFlashAttribute("successMessage", "The vehicle joined the queue.");
		return "redirect:/routes/" + id;
	}

	private String show(Long id, Model model) {
		model.addAttribute("route", routeService.findById(id));
		model.addAttribute("queue", routeService.findActiveQueue(id));
		model.addAttribute("availableVehicles", departureService.findAvailableVehicles());
		if (!model.containsAttribute("joinQueueForm")) {
			model.addAttribute("joinQueueForm", new JoinQueueForm());
		}
		return "routes/detail";
	}
}
