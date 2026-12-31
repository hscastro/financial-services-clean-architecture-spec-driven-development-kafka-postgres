package com.hscastro.customer.domain.entities;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClienteTest {

	@Test
	void deveCriarClientePfComDataNascimento() {
		Cliente cliente = Cliente.criar(
				TipoPessoa.PF,
				"529.982.247-25",
				"Maria Silva",
				LocalDate.of(1990, 5, 20),
				null,
				null,
				null,
				enderecoPadrao(),
				"maria@email.com",
				"11999998888",
				StatusCliente.PENDING_KYC);

		assertNotNull(cliente.id());
		assertEquals(TipoPessoa.PF, cliente.tipoPessoa());
		assertEquals("52998224725", cliente.documento().valor());
		assertEquals(LocalDate.of(1990, 5, 20), cliente.dataNascimento());
		assertNull(cliente.dataConstituicao());
		assertEquals(StatusCliente.PENDING_KYC, cliente.status());
	}

	@Test
	void deveCriarClientePjComDataConstituicaoERazaoSocial() {
		Cliente cliente = Cliente.criar(
				TipoPessoa.PJ,
				"04.252.011/0001-10",
				"Empresa Exemplo",
				null,
				LocalDate.of(2015, 1, 10),
				"Empresa Exemplo LTDA",
				"Exemplo",
				enderecoPadrao(),
				"contato@empresa.com",
				"1133334444",
				StatusCliente.ACTIVE);

		assertEquals(TipoPessoa.PJ, cliente.tipoPessoa());
		assertEquals(LocalDate.of(2015, 1, 10), cliente.dataConstituicao());
		assertEquals("Empresa Exemplo LTDA", cliente.razaoSocial());
		assertEquals("Exemplo", cliente.nomeFantasia());
		assertNull(cliente.dataNascimento());
	}

	@Test
	void deveExigirDataNascimentoParaPf() {
		DomainException ex = assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PF,
				"529.982.247-25",
				"Maria Silva",
				null,
				null,
				null,
				null,
				enderecoPadrao(),
				null,
				null,
				StatusCliente.PENDING_KYC));
		assertTrue(ex.getMessage().contains("data_nascimento"));
	}

	@Test
	void deveExigirDataConstituicaoERazaoSocialParaPj() {
		assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PJ,
				"04.252.011/0001-10",
				"Empresa",
				null,
				null,
				"Razao",
				null,
				enderecoPadrao(),
				null,
				null,
				StatusCliente.ACTIVE));

		assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PJ,
				"04.252.011/0001-10",
				"Empresa",
				null,
				LocalDate.of(2015, 1, 10),
				null,
				null,
				enderecoPadrao(),
				null,
				null,
				StatusCliente.ACTIVE));
	}

	@Test
	void deveRejeitarStatusInicialBloqueado() {
		assertThrows(DomainException.class, () -> Cliente.criar(
				TipoPessoa.PF,
				"529.982.247-25",
				"Maria",
				LocalDate.of(1990, 1, 1),
				null,
				null,
				null,
				enderecoPadrao(),
				null,
				null,
				StatusCliente.BLOCKED));
	}

	@Test
	void statusDevePermitirTransicoesValidas() {
		assertTrue(StatusCliente.PENDING_KYC.podeTransicionarPara(StatusCliente.ACTIVE));
		assertTrue(StatusCliente.ACTIVE.podeTransicionarPara(StatusCliente.BLOCKED));
		assertTrue(StatusCliente.BLOCKED.podeTransicionarPara(StatusCliente.ACTIVE));
	}

	private static Endereco enderecoPadrao() {
		return Endereco.of("Rua das Flores", "100", "Apto 1", "Centro", "São Paulo", "sp", "01310-100");
	}
}
