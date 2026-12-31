package com.hscastro.customer.application.usecases;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.domain.entities.Cliente;

import java.util.Objects;
import java.util.UUID;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ConsultarClienteUseCase {

	@NonNull
	private final ClienteRepositoryPort clienteRepository;

	public Cliente executar(UUID idCliente, String correlationId) {
		Objects.requireNonNull(idCliente, "idCliente é obrigatório");

		Cliente cliente = clienteRepository.buscarPorId(idCliente)
				.orElseThrow(() -> new ClienteNaoEncontradoException(idCliente));

		log.info("Cliente consultado id={} documento={} correlation_id={}",
				cliente.id(),
				cliente.documento().mascarado(),
				safeCorrelation(correlationId));
		return cliente;
	}

	private static String safeCorrelation(String correlationId) {
		return correlationId == null || correlationId.isBlank() ? "n/a" : correlationId;
	}
}
