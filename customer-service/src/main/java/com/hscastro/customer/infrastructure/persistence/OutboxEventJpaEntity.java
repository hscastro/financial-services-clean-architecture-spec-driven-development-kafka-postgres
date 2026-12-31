package com.hscastro.customer.infrastructure.persistence;

import com.hscastro.customer.domain.entities.ClienteStatusAlterado;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboxEventJpaEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "event_type", nullable = false, length = 100)
	private String eventType;

	@Column(name = "aggregate_type", nullable = false, length = 100)
	private String aggregateType;

	@Column(name = "aggregate_id", nullable = false)
	private UUID aggregateId;

	@Column(name = "partition_key", nullable = false, length = 100)
	private String partitionKey;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "payload", nullable = false, columnDefinition = "jsonb")
	private String payload;

	@Column(name = "correlation_id", length = 255)
	private String correlationId;

	@Column(name = "causation_id", length = 255)
	private String causationId;

	@Column(name = "status", nullable = false, length = 20)
	private String status;

	@Column(name = "attempts", nullable = false)
	private int attempts;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "published_at")
	private Instant publishedAt;

	public static OutboxEventJpaEntity pendente(
			ClienteStatusAlterado evento,
			String payload,
			Instant criadoEm) {
		OutboxEventJpaEntity entity = new OutboxEventJpaEntity();
		entity.id = UUID.randomUUID();
		entity.eventType = "ClienteStatusAlterado";
		entity.aggregateType = "Cliente";
		entity.aggregateId = evento.idCliente();
		entity.partitionKey = evento.idCliente().toString();
		entity.payload = payload;
		entity.correlationId = evento.correlationId();
		entity.causationId = evento.causationId();
		entity.status = "PENDING";
		entity.attempts = 0;
		entity.createdAt = criadoEm;
		return entity;
	}
}
