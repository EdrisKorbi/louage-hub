package tn.louagehub.louage_hub.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JoinQueueForm {

	@NotNull(message = "Choose a vehicle")
	private Long vehicleId;
}
