package com.hscastro.customer.interfaces.adapters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hscastro.customer.application.usecases.ports.OutboxPort;
import com.hscastro.customer.domain.entities.ClienteStatusAlterado;
import com.hscastro.customer.infrastructure.persistence.OutboxEventJpaEntity;
import com.hscastro.customer.infrastructure.persistence.OutboxEventJpaRepository;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OutboxGateway implements OutboxPort {

	@NonNull
	private final OutboxEventJpaRepository repository;

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	@Override
	@Transactional
	public void registrar(ClienteStatusAlterado evento) {
		repository.save(OutboxEventJpaEntity.pendente(evento, serializarPayload(evento), java.time.Instant.now()));
	}

	private String serializarPayload(ClienteStatusAlterado evento) {
		Map<String, String> payload = Map.of(
				"id_cliente", evento.idCliente().toString(),
				"status_anterior", evento.statusAnterior().name(),
				"status_novo", evento.statusNovo().name(),
				"motivo", evento.motivo().name());
		try {
			return OBJECT_MAPPER.writeValueAsString(payload);
		} catch (JsonProcessingException exception) {
			throw new IllegalStateException("Falha ao serializar evento de status do cliente", exception);
		}
	}
}
