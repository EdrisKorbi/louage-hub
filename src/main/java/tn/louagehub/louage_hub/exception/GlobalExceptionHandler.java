package tn.louagehub.louage_hub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleNotFound(ResourceNotFoundException exception, Model model) {
		model.addAttribute("message", exception.getMessage());
		return "error/404";
	}

	@ExceptionHandler(QueueRuleException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public String handleQueueRule(QueueRuleException exception, Model model) {
		model.addAttribute("message", exception.getMessage());
		return "error/general";
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleBadParameter(Model model) {
		model.addAttribute("message", "That address is not valid.");
		return "error/general";
	}
}
