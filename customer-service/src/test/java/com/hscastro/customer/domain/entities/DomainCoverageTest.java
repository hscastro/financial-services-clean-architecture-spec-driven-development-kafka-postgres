package com.hscastro.customer.domain.entities;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainCoverageTest {

	@Test
	void clienteDeveValidarNomeEmailEDatasFuturas() {
		assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PF, "529.982.247-25", " ", LocalDate.of(1990, 1, 1),
				null, null, null, endereco(), null, null, StatusCliente.ACTIVE));

		assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PF, "529.982.247-25", "Maria", LocalDate.now().plusDays(1),
				null, null, null, endereco(), null, null, StatusCliente.ACTIVE));

		assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PJ, "04.252.011/0001-10", "Empresa", null,
				LocalDate.now().plusDays(1), "Razao", null, endereco(), null, null, StatusCliente.ACTIVE));

		assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PF, "529.982.247-25", "Maria", LocalDate.of(1990, 1, 1),
				null, null, null, endereco(), "invalido", null, StatusCliente.ACTIVE));
	}

	@Test
	void clienteReconstituirEEqualsDeDocumentos() {
		Documento doc = Documento.of("52998224725", TipoPessoa.PF);
		Documento mesmo = Documento.of("529.982.247-25", TipoPessoa.PF);
		assertEquals(doc, mesmo);
		assertEquals(doc.hashCode(), mesmo.hashCode());
		assertEquals(doc.mascarado(), doc.toString());
		assertNotEquals(doc, Documento.of("04252011000110", TipoPessoa.PJ));

		Cliente cliente = Cliente.reconstituir(
				UUID.randomUUID(),
				TipoPessoa.PF,
				doc,
				"Maria",
				LocalDate.of(1990, 1, 1),
				null,
				null,
				null,
				endereco(),
				null,
				null,
				StatusCliente.ACTIVE,
				Instant.parse("2024-01-01T00:00:00Z"));
		assertEquals("Maria", cliente.nome());
		assertEquals(StatusCliente.BLOCKED, cliente.alterarStatus(StatusCliente.BLOCKED).status());
		assertTrue(Elegibilidade.avaliar(StatusCliente.ACTIVE).elegivel());
		assertEquals(MotivoElegibilidade.APTO_PARA_NOVOS_CONTRATOS,
				Elegibilidade.avaliar(StatusCliente.ACTIVE).motivo());
	}

	@Test
	void documentoCnpjComDigitosIguaisEEnderecoInvalido() {
		assertThrows(DomainException.class, () -> Documento.of("00000000000000", TipoPessoa.PJ));
		assertThrows(DomainException.class,
				() -> Endereco.of("Rua", "1", null, "Bairro", "Cidade", "SAO", "01310100"));
		assertThrows(DomainException.class,
				() -> Endereco.of("Rua", "1", null, "Bairro", "Cidade", "SP", "123"));

		Endereco curto = Endereco.of("AB", "1", null, "Bairro", "Cidade", "SP", "01310100");
		assertEquals("***", curto.logradouroMascarado());

		Endereco a = endereco();
		Endereco b = endereco();
		assertEquals(a, b);
		assertEquals(a.hashCode(), b.hashCode());
		assertNotEquals(a, Endereco.of("Outra", "1", null, "Bairro", "Cidade", "SP", "01310100"));
	}

	@Test
	void statusTransicoesEIniciais() {
		assertFalse(StatusCliente.isStatusInicialPermitido(null));
		assertFalse(StatusCliente.isStatusInicialPermitido(StatusCliente.BLOCKED));
		assertTrue(StatusCliente.isStatusInicialPermitido(StatusCliente.PENDING_KYC));
		assertFalse(StatusCliente.PENDING_KYC.podeTransicionarPara(null));
		assertFalse(StatusCliente.PENDING_KYC.podeTransicionarPara(StatusCliente.PENDING_KYC));
		assertTrue(StatusCliente.PENDING_KYC.podeTransicionarPara(StatusCliente.BLOCKED));
		assertTrue(StatusCliente.ACTIVE.podeTransicionarPara(StatusCliente.PENDING_KYC));
		assertTrue(StatusCliente.BLOCKED.podeTransicionarPara(StatusCliente.PENDING_KYC));
		assertThrows(NullPointerException.class, () -> Elegibilidade.avaliar(null));
	}

	private static Endereco endereco() {
		return Endereco.of("Rua das Flores", "100", null, "Centro", "São Paulo", "SP", "01310100");
	}
}
