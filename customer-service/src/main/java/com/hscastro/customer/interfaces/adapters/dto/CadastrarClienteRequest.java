package com.hscastro.customer.interfaces.adapters.dto;

import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CadastrarClienteRequest(
		@NotNull TipoPessoa tipoPessoa,
		@NotBlank String documento,
		@NotBlank String nome,
		LocalDate dataNascimento,
		LocalDate dataConstituicao,
		String razaoSocial,
		String nomeFantasia,
		@NotNull @Valid EnderecoRequest endereco,
		String email,
		String telefone,
		StatusCliente status) {
}
