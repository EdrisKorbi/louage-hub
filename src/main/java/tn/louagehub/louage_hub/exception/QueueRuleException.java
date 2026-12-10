package tn.louagehub.louage_hub.exception;

import lombok.Getter;

@Getter
public class QueueRuleException extends RuntimeException {

	private final Long routeId;

	public QueueRuleException(String message) {
		this(message, null);
	}

	public QueueRuleException(String message, Long routeId) {
		super(message);
		this.routeId = routeId;
	}
}
