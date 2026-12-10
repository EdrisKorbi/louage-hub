package tn.louagehub.louage_hub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservationForm {

	@NotBlank(message = "Enter the passenger name")
	@Size(max = 80, message = "Use at most 80 characters")
	private String passengerName;

	@NotBlank(message = "Enter a phone number")
	@Pattern(regexp = "\\d{8}", message = "Use 8 digits, for example 55123456")
	private String phone;
}
