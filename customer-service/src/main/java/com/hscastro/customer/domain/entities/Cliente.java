package com.hscastro.customer.domain.entities;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
public final class Cliente {

	private final UUID id;
	private final TipoPessoa tipoPessoa;
	private final Documento documento;
	private final String nome;
	private final LocalDate dataNascimento;
	private final LocalDate dataConstituicao;
	private final String razaoSocial;
	private final String nomeFantasia;
	private final Endereco endereco;
	private final String email;
	private final String telefone;
	private final StatusCliente status;
	private final Instant criadoEm;
	private final Long version;

	private Cliente(
			UUID id,
			TipoPessoa tipoPessoa,
			Documento documento,
			String nome,
			LocalDate dataNascimento,
			LocalDate dataConstituicao,
			String razaoSocial,
			String nomeFantasia,
			Endereco endereco,
			String email,
			String telefone,
			StatusCliente status,
			Instant criadoEm,
			Long version) {
		this.id = id;
		this.tipoPessoa = tipoPessoa;
		this.documento = documento;
		this.nome = nome;
		this.dataNascimento = dataNascimento;
		this.dataConstituicao = dataConstituicao;
		this.razaoSocial = razaoSocial;
		this.nomeFantasia = nomeFantasia;
		this.endereco = endereco;
		this.email = email;
		this.telefone = telefone;
		this.status = status;
		this.criadoEm = criadoEm;
		this.version = version;
	}

	public static Cliente criar(
			TipoPessoa tipoPessoa,
			String documentoBruto,
			String nome,
			LocalDate dataNascimento,
			LocalDate dataConstituicao,
			String razaoSocial,
			String nomeFantasia,
			Endereco endereco,
			String email,
			String telefone,
			StatusCliente statusInicial) {
		Objects.requireNonNull(tipoPessoa, "tipoPessoa é obrigatório");
		Objects.requireNonNull(endereco, "endereco é obrigatório");

		if (nome == null || nome.isBlank()) {
			throw new DomainException("nome é obrigatório");
		}
		if (!StatusCliente.isStatusInicialPermitido(statusInicial)) {
			throw new DomainException("status inicial deve ser PENDING_KYC ou ACTIVE");
		}

		Documento documento = Documento.of(documentoBruto, tipoPessoa);
		String emailNormalizado = normalizarContatoOpcional(email, "email");
		String telefoneNormalizado = normalizarContatoOpcional(telefone, "telefone");

		LocalDate nascimento = null;
		LocalDate constituicao = null;
		String razao = null;
		String fantasia = null;

		if (tipoPessoa == TipoPessoa.PF) {
			if (dataNascimento == null) {
				throw new DomainException("data_nascimento é obrigatória para PF");
			}
			if (dataNascimento.isAfter(LocalDate.now())) {
				throw new DomainException("data_nascimento não pode ser futura");
			}
			nascimento = dataNascimento;
		} else {
			if (dataConstituicao == null) {
				throw new DomainException("data_constituicao é obrigatória para PJ");
			}
			if (dataConstituicao.isAfter(LocalDate.now())) {
				throw new DomainException("data_constituicao não pode ser futura");
			}
			if (razaoSocial == null || razaoSocial.isBlank()) {
				throw new DomainException("razao_social é obrigatória para PJ");
			}
			constituicao = dataConstituicao;
			razao = razaoSocial.trim();
			fantasia = nomeFantasia == null || nomeFantasia.isBlank() ? null : nomeFantasia.trim();
		}

		return new Cliente(
				UUID.randomUUID(),
				tipoPessoa,
				documento,
				nome.trim(),
				nascimento,
				constituicao,
				razao,
				fantasia,
				endereco,
				emailNormalizado,
				telefoneNormalizado,
				statusInicial,
				Instant.now(),
				null);
	}

	public static Cliente reconstituir(
			UUID id,
			TipoPessoa tipoPessoa,
			Documento documento,
			String nome,
			LocalDate dataNascimento,
			LocalDate dataConstituicao,
			String razaoSocial,
			String nomeFantasia,
			Endereco endereco,
			String email,
			String telefone,
			StatusCliente status,
			Instant criadoEm) {
		return reconstituir(
				id,
				tipoPessoa,
				documento,
				nome,
				dataNascimento,
				dataConstituicao,
				razaoSocial,
				nomeFantasia,
				endereco,
				email,
				telefone,
				status,
				criadoEm,
				null);
	}

	public static Cliente reconstituir(
			UUID id,
			TipoPessoa tipoPessoa,
			Documento documento,
			String nome,
			LocalDate dataNascimento,
			LocalDate dataConstituicao,
			String razaoSocial,
			String nomeFantasia,
			Endereco endereco,
			String email,
			String telefone,
			StatusCliente status,
			Instant criadoEm,
			Long version) {
		return new Cliente(
				id,
				tipoPessoa,
				documento,
				nome,
				dataNascimento,
				dataConstituicao,
				razaoSocial,
				nomeFantasia,
				endereco,
				email,
				telefone,
				status,
				criadoEm,
				version);
	}

	public Cliente alterarStatus(StatusCliente novoStatus) {
		if (!status.podeTransicionarPara(novoStatus)) {
			throw new DomainException("transição de status inválida: " + status + " -> " + novoStatus);
		}
		return new Cliente(
				id,
				tipoPessoa,
				documento,
				nome,
				dataNascimento,
				dataConstituicao,
				razaoSocial,
				nomeFantasia,
				endereco,
				email,
				telefone,
				novoStatus,
				criadoEm,
				version);
	}

	private static String normalizarContatoOpcional(String valor, String campo) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		String trim = valor.trim();
		if ("email".equals(campo) && !trim.contains("@")) {
			throw new DomainException("email inválido");
		}
		return trim;
	}

}
