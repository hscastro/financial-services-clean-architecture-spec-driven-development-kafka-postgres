package com.hscastro.customer.application.usecases;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.application.usecases.ports.OutboxPort;
import com.hscastro.customer.application.usecases.ports.UnitOfWorkPort;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.ClienteStatusAlterado;

import java.util.Objects;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AlterarStatusClienteUseCase {

	@NonNull
	private final ClienteRepositoryPort clienteRepository;

	@NonNull
	private final OutboxPort outbox;

	@NonNull
	private final UnitOfWorkPort unitOfWork;

	public Cliente executar(AlterarStatusClienteCommand command) {
		Objects.requireNonNull(command, "command é obrigatório");
		Objects.requireNonNull(command.idCliente(), "idCliente é obrigatório");
		Objects.requireNonNull(command.status(), "status é obrigatório");
		Objects.requireNonNull(command.motivo(), "motivo é obrigatório");

		return unitOfWork.executar(() -> {
			Cliente atual = clienteRepository.buscarPorId(command.idCliente())
					.orElseThrow(() -> new ClienteNaoEncontradoException(command.idCliente()));
			Cliente atualizado = atual.alterarStatus(command.status());
			ClienteStatusAlterado evento = new ClienteStatusAlterado(
					atualizado.id(),
					atual.status(),
					atualizado.status(),
					command.motivo(),
					command.correlationId(),
					command.causationId());

			Cliente persistido = clienteRepository.salvar(atualizado);
			outbox.registrar(evento);
			return persistido;
		});
	}
}
