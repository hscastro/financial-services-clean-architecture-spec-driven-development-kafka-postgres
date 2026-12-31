package com.hscastro.customer.application.usecases;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Elegibilidade;

import java.util.Objects;
import java.util.UUID;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AvaliarElegibilidadeUseCase {

	@NonNull
	private final ClienteRepositoryPort clienteRepository;

	public Elegibilidade executar(UUID idCliente) {
		Objects.requireNonNull(idCliente, "idCliente é obrigatório");
		Cliente cliente = clienteRepository.buscarPorId(idCliente)
				.orElseThrow(() -> new ClienteNaoEncontradoException(idCliente));
		return Elegibilidade.avaliar(cliente.status());
	}
}
