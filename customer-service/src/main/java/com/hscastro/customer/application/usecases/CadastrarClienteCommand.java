package com.hscastro.customer.application.usecases;

import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;

import java.time.LocalDate;

public record CadastrarClienteCommand(
		TipoPessoa tipoPessoa,
		String documento,
		String nome,
		LocalDate dataNascimento,
		LocalDate dataConstituicao,
		String razaoSocial,
		String nomeFantasia,
		String logradouro,
		String numero,
		String complemento,
		String bairro,
		String cidade,
		String uf,
		String cep,
		String email,
		String telefone,
		StatusCliente status,
		String correlationId) {
}
