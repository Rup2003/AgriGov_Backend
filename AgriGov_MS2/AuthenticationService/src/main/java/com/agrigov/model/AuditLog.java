package com.agrigov.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "audit_logs")
public class AuditLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String event;

	@Column(nullable = true)
	private String actor;

	@Column(nullable = true)
	private String target;

	@Column(length = 2000)
	private String metadata;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@PrePersist
	public void onCreate() {
		this.createdAt = Instant.now();
	}
}
