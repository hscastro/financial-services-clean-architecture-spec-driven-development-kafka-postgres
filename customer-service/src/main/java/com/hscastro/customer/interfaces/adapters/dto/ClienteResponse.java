package com.hscastro.customer.interfaces.adapters.dto;

import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ClienteResponse(
		UUID idCliente,
		TipoPessoa tipoPessoa,
		String documento,
		String nome,
		LocalDate dataNascimento,
		LocalDate dataConstituicao,
		String razaoSocial,
		String nomeFantasia,
		EnderecoResponse endereco,
		String email,
		String telefone,
		StatusCliente status,
		Instant criadoEm) {
}
