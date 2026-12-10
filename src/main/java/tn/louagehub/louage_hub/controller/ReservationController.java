package tn.louagehub.louage_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.dto.CancelReservationForm;
import tn.louagehub.louage_hub.dto.ReservationForm;
import tn.louagehub.louage_hub.dto.ReserveOutcome;
import tn.louagehub.louage_hub.exception.QueueRuleException;
import tn.louagehub.louage_hub.service.ReservationService;

@Controller
@RequiredArgsConstructor
public class ReservationController {

	private final ReservationService reservationService;

	@GetMapping("/departures/{id}/reserve")
	public String form(@PathVariable Long id, Model model) {
		model.addAttribute("departure", reservationService.findDepartureForReservation(id));
		if (!model.containsAttribute("reservationForm")) {
			model.addAttribute("reservationForm", new ReservationForm());
		}
		return "reservations/form";
	}

	@PostMapping("/departures/{id}/reservations")
	public String reserve(
			@PathVariable Long id,
			@Valid @ModelAttribute("reservationForm") ReservationForm form,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("departure", reservationService.findDepartureForReservation(id));
			return "reservations/form";
		}
		try {
			ReserveOutcome outcome = reservationService.reserve(id, form.getPassengerName(), form.getPhone());
			String message = "Seat " + outcome.seatOrder() + " is reserved.";
			if (outcome.nowBoarding()) {
				message += " The louage is full and is now boarding.";
			}
			redirectAttributes.addFlashAttribute("successMessage", message);
			return "redirect:/reservations/" + outcome.reservationId();
		}
		catch (QueueRuleException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
			return "redirect:/departures/" + id + "/reserve";
		}
	}

	@GetMapping("/reservations/{id}")
	public String detail(@PathVariable Long id, Model model) {
		model.addAttribute("reservation", reservationService.findDetail(id));
		if (!model.containsAttribute("cancelReservationForm")) {
			model.addAttribute("cancelReservationForm", new CancelReservationForm());
		}
		return "reservations/detail";
	}

	@PostMapping("/reservations/{id}/cancel")
	public String cancel(
			@PathVariable Long id,
			@Valid @ModelAttribute("cancelReservationForm") CancelReservationForm form,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("reservation", reservationService.findDetail(id));
			return "reservations/detail";
		}
		try {
			boolean reopened = reservationService.cancel(id, form.getPhone());
			String message = "The reservation was cancelled.";
			if (reopened) {
				message += " A seat is free again, so the louage returned to the queue.";
			}
			redirectAttributes.addFlashAttribute("successMessage", message);
		}
		catch (QueueRuleException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
		}
		return "redirect:/reservations/" + id;
	}
}
