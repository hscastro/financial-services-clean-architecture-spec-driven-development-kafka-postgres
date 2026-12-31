package com.hscastro.customer.application.usecases;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Documento;
import com.hscastro.customer.domain.entities.Endereco;
import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsultarClienteUseCaseTest {

	@Test
	void deveRetornarClienteQuandoEncontrado() {
		Cliente existente = Cliente.criar(
				TipoPessoa.PF,
				"529.982.247-25",
				"Maria",
				LocalDate.of(1990, 1, 1),
				null,
				null,
				null,
				Endereco.of("Rua A", "1", null, "Bairro", "Cidade", "SP", "01310100"),
				null,
				null,
				StatusCliente.ACTIVE);

		ConsultarClienteUseCase useCase = new ConsultarClienteUseCase(new ClienteRepositoryPort() {
			@Override
			public Cliente salvar(Cliente cliente) {
				return cliente;
			}

			@Override
			public Optional<Cliente> buscarPorId(UUID id) {
				return Optional.of(existente);
			}

			@Override
			public boolean existePorDocumento(Documento documento) {
				return false;
			}
		});

		Cliente encontrado = useCase.executar(existente.id(), "corr-2");
		assertEquals(existente.id(), encontrado.id());
	}

	@Test
	void deveFalharQuandoNaoEncontrado() {
		ConsultarClienteUseCase useCase = new ConsultarClienteUseCase(new ClienteRepositoryPort() {
			@Override
			public Cliente salvar(Cliente cliente) {
				return cliente;
			}

			@Override
			public Optional<Cliente> buscarPorId(UUID id) {
				return Optional.empty();
			}

			@Override
			public boolean existePorDocumento(Documento documento) {
				return false;
			}
		});

		assertThrows(ClienteNaoEncontradoException.class,
				() -> useCase.executar(UUID.randomUUID(), "corr-3"));
	}
}
