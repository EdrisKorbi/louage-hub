package tn.louagehub.louage_hub.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"origin_id", "destination_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Route {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "origin_id", nullable = false)
	private Station origin;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "destination_id", nullable = false)
	private Station destination;

	@Column(nullable = false, precision = 8, scale = 3)
	private BigDecimal price;
}
