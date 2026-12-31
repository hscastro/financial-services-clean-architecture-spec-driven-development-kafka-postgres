package com.hscastro.customer.application.usecases;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Endereco;
import com.hscastro.customer.domain.entities.StatusCliente;

import java.util.Objects;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class CadastrarClienteUseCase {

	@NonNull
	private final ClienteRepositoryPort clienteRepository;

	public Cliente executar(CadastrarClienteCommand command) {
		Objects.requireNonNull(command, "command é obrigatório");

		StatusCliente status = command.status() == null ? StatusCliente.PENDING_KYC : command.status();

		Endereco endereco = Endereco.of(
				command.logradouro(),
				command.numero(),
				command.complemento(),
				command.bairro(),
				command.cidade(),
				command.uf(),
				command.cep());

		Cliente cliente = Cliente.criar(
				command.tipoPessoa(),
				command.documento(),
				command.nome(),
				command.dataNascimento(),
				command.dataConstituicao(),
				command.razaoSocial(),
				command.nomeFantasia(),
				endereco,
				command.email(),
				command.telefone(),
				status);

		if (clienteRepository.existePorDocumento(cliente.documento())) {
			throw new DocumentoDuplicadoException(
					"Já existe cliente com documento " + cliente.documento().mascarado());
		}

		Cliente persistido = clienteRepository.salvar(cliente);
		log.info("Cliente cadastrado id={} documento={} correlation_id={}",
				persistido.id(),
				persistido.documento().mascarado(),
				safeCorrelation(command.correlationId()));
		return persistido;
	}

	private static String safeCorrelation(String correlationId) {
		return correlationId == null || correlationId.isBlank() ? "n/a" : correlationId;
	}
}
