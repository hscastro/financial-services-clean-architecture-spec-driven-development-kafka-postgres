package com.hscastro.customer.application.usecases;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.application.usecases.ports.OutboxPort;
import com.hscastro.customer.application.usecases.ports.UnitOfWorkPort;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.ClienteStatusAlterado;
import com.hscastro.customer.domain.entities.Documento;
import com.hscastro.customer.domain.entities.DomainException;
import com.hscastro.customer.domain.entities.Elegibilidade;
import com.hscastro.customer.domain.entities.Endereco;
import com.hscastro.customer.domain.entities.MotivoAlteracaoStatus;
import com.hscastro.customer.domain.entities.MotivoElegibilidade;
import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatusClienteUseCaseTest {

	@Test
	void deveAvaliarElegibilidadeDeAcordoComStatus() {
		InMemoryClienteRepository repository = new InMemoryClienteRepository();
		AvaliarElegibilidadeUseCase useCase = new AvaliarElegibilidadeUseCase(repository);

		Cliente active = cliente(StatusCliente.ACTIVE);
		Cliente pending = cliente(StatusCliente.PENDING_KYC);
		Cliente blocked = cliente(StatusCliente.ACTIVE).alterarStatus(StatusCliente.BLOCKED);
		repository.salvar(active);
		repository.salvar(pending);
		repository.salvar(blocked);

		Elegibilidade activeResult = useCase.executar(active.id());
		assertTrue(activeResult.elegivel());
		assertEquals(MotivoElegibilidade.APTO_PARA_NOVOS_CONTRATOS, activeResult.motivo());

		Elegibilidade pendingResult = useCase.executar(pending.id());
		assertEquals(false, pendingResult.elegivel());
		assertEquals(MotivoElegibilidade.KYC_PENDENTE, pendingResult.motivo());

		Elegibilidade blockedResult = useCase.executar(blocked.id());
		assertEquals(false, blockedResult.elegivel());
		assertEquals(MotivoElegibilidade.CLIENTE_BLOQUEADO, blockedResult.motivo());
	}

	@Test
	void devePersistirAlteracaoERegistrarEventoSemTextoLivre() {
		InMemoryClienteRepository repository = new InMemoryClienteRepository();
		List<ClienteStatusAlterado> eventos = new ArrayList<>();
		Cliente active = cliente(StatusCliente.ACTIVE);
		repository.salvar(active);

		AlterarStatusClienteUseCase useCase = new AlterarStatusClienteUseCase(
				repository,
				eventos::add,
				Supplier::get);

		Cliente result = useCase.executar(new AlterarStatusClienteCommand(
				active.id(),
				StatusCliente.BLOCKED,
				MotivoAlteracaoStatus.RISK_REVIEW,
				"corr-1",
				"cause-1"));

		assertEquals(StatusCliente.BLOCKED, result.status());
		assertEquals(StatusCliente.BLOCKED, repository.buscarPorId(active.id()).orElseThrow().status());
		assertEquals(1, eventos.size());
		assertEquals(active.id(), eventos.getFirst().idCliente());
		assertEquals(StatusCliente.ACTIVE, eventos.getFirst().statusAnterior());
		assertEquals(StatusCliente.BLOCKED, eventos.getFirst().statusNovo());
		assertEquals(MotivoAlteracaoStatus.RISK_REVIEW, eventos.getFirst().motivo());
		assertEquals("corr-1", eventos.getFirst().correlationId());
		assertEquals("cause-1", eventos.getFirst().causationId());
	}

	@Test
	void naoDeveRegistrarEventoQuandoTransicaoForInvalida() {
		InMemoryClienteRepository repository = new InMemoryClienteRepository();
		List<ClienteStatusAlterado> eventos = new ArrayList<>();
		Cliente active = cliente(StatusCliente.ACTIVE);
		repository.salvar(active);

		AlterarStatusClienteUseCase useCase = new AlterarStatusClienteUseCase(
				repository,
				eventos::add,
				Supplier::get);

		assertThrows(DomainException.class, () -> useCase.executar(new AlterarStatusClienteCommand(
				active.id(),
				StatusCliente.ACTIVE,
				MotivoAlteracaoStatus.RISK_REVIEW,
				"corr-1",
				null)));
		assertTrue(eventos.isEmpty());
		assertEquals(StatusCliente.ACTIVE, repository.buscarPorId(active.id()).orElseThrow().status());
	}

	private static Cliente cliente(StatusCliente status) {
		return Cliente.criar(
				TipoPessoa.PF,
				"529.982.247-25",
				"Maria Silva",
				LocalDate.of(1990, 5, 20),
				null,
				null,
				null,
				Endereco.of("Rua das Flores", "100", null, "Centro", "São Paulo", "SP", "01310-100"),
				null,
				null,
				status);
	}

	private static final class InMemoryClienteRepository implements ClienteRepositoryPort {
		private final Map<UUID, Cliente> clientes = new HashMap<>();

		@Override
		public Cliente salvar(Cliente cliente) {
			clientes.put(cliente.id(), cliente);
			return cliente;
		}

		@Override
		public Optional<Cliente> buscarPorId(UUID id) {
			return Optional.ofNullable(clientes.get(id));
		}

		@Override
		public boolean existePorDocumento(Documento documento) {
			return clientes.values().stream().anyMatch(cliente -> cliente.documento().equals(documento));
		}
	}
}
