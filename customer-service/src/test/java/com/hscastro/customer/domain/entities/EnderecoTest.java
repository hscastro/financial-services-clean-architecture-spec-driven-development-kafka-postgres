package com.hscastro.customer.domain.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnderecoTest {

	@Test
	void deveNormalizarUfECep() {
		Endereco endereco = Endereco.of("Rua A", "10", null, "Bairro", "Cidade", "sp", "01310-100");

		assertEquals("SP", endereco.uf());
		assertEquals("01310100", endereco.cep());
		assertEquals("Rua***", endereco.logradouroMascarado());
	}

	@Test
	void deveRejeitarCamposObrigatoriosAusentes() {
		assertThrows(DomainException.class,
				() -> Endereco.of(" ", "10", null, "Bairro", "Cidade", "SP", "01310100"));
	}
}
