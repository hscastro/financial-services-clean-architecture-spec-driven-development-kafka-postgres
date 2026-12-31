package com.hscastro.customer.application.usecases;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Documento;
import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CadastrarClienteUseCaseTest {

	private InMemoryClienteRepository repository;
	private CadastrarClienteUseCase useCase;

	@BeforeEach
	void setUp() {
		repository = new InMemoryClienteRepository();
		useCase = new CadastrarClienteUseCase(repository);
	}

	@Test
	void deveCadastrarClientePf() {
		Cliente cliente = useCase.executar(comandoPf("529.982.247-25"));

		assertEquals("52998224725", cliente.documento().valor());
		assertEquals(StatusCliente.PENDING_KYC, cliente.status());
		assertTrue(repository.existePorDocumento(cliente.documento()));
	}

	@Test
	void deveFalharQuandoDocumentoDuplicado() {
		useCase.executar(comandoPf("529.982.247-25"));

		assertThrows(DocumentoDuplicadoException.class, () -> useCase.executar(comandoPf("52998224725")));
	}

	private static CadastrarClienteCommand comandoPf(String documento) {
		return new CadastrarClienteCommand(
				TipoPessoa.PF,
				documento,
				"Maria Silva",
				LocalDate.of(1990, 5, 20),
				null,
				null,
				null,
				"Rua das Flores",
				"100",
				null,
				"Centro",
				"São Paulo",
				"SP",
				"01310100",
				"maria@email.com",
				"11999998888",
				null,
				"corr-1");
	}

	private static final class InMemoryClienteRepository implements ClienteRepositoryPort {
		private final Map<UUID, Cliente> byId = new HashMap<>();
		private final Map<String, Cliente> byDocumento = new HashMap<>();

		@Override
		public Cliente salvar(Cliente cliente) {
			byId.put(cliente.id(), cliente);
			byDocumento.put(cliente.documento().valor(), cliente);
			return cliente;
		}

		@Override
		public Optional<Cliente> buscarPorId(UUID id) {
			return Optional.ofNullable(byId.get(id));
		}

		@Override
		public boolean existePorDocumento(Documento documento) {
			return byDocumento.containsKey(documento.valor());
		}
	}
}
