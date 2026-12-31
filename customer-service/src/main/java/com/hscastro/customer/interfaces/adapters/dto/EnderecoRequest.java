package com.hscastro.customer.interfaces.adapters.dto;

import jakarta.validation.constraints.NotBlank;

public record EnderecoRequest(
		@NotBlank String logradouro,
		@NotBlank String numero,
		String complemento,
		@NotBlank String bairro,
		@NotBlank String cidade,
		@NotBlank String uf,
		@NotBlank String cep) {
}
