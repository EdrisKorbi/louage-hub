package tn.louagehub.louage_hub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelReservationForm {

	@NotBlank(message = "Enter the phone number used for this reservation")
	@Pattern(regexp = "\\d{8}", message = "Use 8 digits, for example 55123456")
	private String phone;
}
