package com.hscastro.customer.domain.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentoTest {

	@Test
	void deveAceitarCpfValidoENormalizar() {
		Documento documento = Documento.of("529.982.247-25", TipoPessoa.PF);

		assertEquals("52998224725", documento.valor());
		assertEquals(TipoPessoa.PF, documento.tipoPessoa());
		assertEquals("***.982.***-25", documento.mascarado());
	}

	@Test
	void deveAceitarCnpjValidoENormalizar() {
		Documento documento = Documento.of("04.252.011/0001-10", TipoPessoa.PJ);

		assertEquals("04252011000110", documento.valor());
		assertTrue(documento.mascarado().contains("0001"));
	}

	@Test
	void deveRejeitarCpfComDigitoInvalido() {
		DomainException ex = assertThrows(
				DomainException.class,
				() -> Documento.of("529.982.247-24", TipoPessoa.PF));
		assertEquals("CPF inválido", ex.getMessage());
	}

	@Test
	void deveRejeitarCnpjComDigitoInvalido() {
		DomainException ex = assertThrows(
				DomainException.class,
				() -> Documento.of("04.252.011/0001-11", TipoPessoa.PJ));
		assertEquals("CNPJ inválido", ex.getMessage());
	}

	@Test
	void deveRejeitarCpfComTodosDigitosIguais() {
		assertThrows(DomainException.class, () -> Documento.of("11111111111", TipoPessoa.PF));
	}

	@Test
	void deveRejeitarTamanhoIncorreto() {
		assertThrows(DomainException.class, () -> Documento.of("123", TipoPessoa.PF));
		assertThrows(DomainException.class, () -> Documento.of("123", TipoPessoa.PJ));
	}

	@Test
	void deveRejeitarDocumentoVazio() {
		assertThrows(DomainException.class, () -> Documento.of(" ", TipoPessoa.PF));
	}
}
