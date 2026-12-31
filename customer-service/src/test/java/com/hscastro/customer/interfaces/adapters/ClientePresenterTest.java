package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Endereco;
import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;
import com.hscastro.customer.interfaces.adapters.dto.ClienteResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientePresenterTest {

	@Test
	void deveMascararDadosSensiveis() {
		Cliente cliente = Cliente.criar(
				TipoPessoa.PF,
				"529.982.247-25",
				"Maria Silva",
				LocalDate.of(1990, 5, 20),
				null,
				null,
				null,
				Endereco.of("Rua das Flores", "100", null, "Centro", "São Paulo", "SP", "01310100"),
				"maria.silva@email.com",
				"11987654321",
				StatusCliente.ACTIVE);

		ClienteResponse response = ClientePresenter.toMaskedResponse(cliente);

		assertEquals("***.982.***-25", response.documento());
		assertEquals("m***@email.com", response.email());
		assertEquals("***4321", response.telefone());
		assertTrue(response.endereco().logradouro().startsWith("Rua"));
		assertTrue(response.endereco().logradouro().endsWith("***"));
	}
}
