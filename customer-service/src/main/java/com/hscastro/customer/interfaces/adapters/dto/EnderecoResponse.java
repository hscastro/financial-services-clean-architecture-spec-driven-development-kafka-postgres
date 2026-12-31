package com.hscastro.customer.interfaces.adapters.dto;

public record EnderecoResponse(
		String logradouro,
		String numero,
		String complemento,
		String bairro,
		String cidade,
		String uf,
		String cep) {
}
