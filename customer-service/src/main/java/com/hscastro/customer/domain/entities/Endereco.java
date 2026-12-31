package com.hscastro.customer.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@EqualsAndHashCode
public final class Endereco {

	private final String logradouro;
	private final String numero;
	private final String complemento;
	private final String bairro;
	private final String cidade;
	private final String uf;
	private final String cep;

	private Endereco(
			String logradouro,
			String numero,
			String complemento,
			String bairro,
			String cidade,
			String uf,
			String cep) {
		this.logradouro = logradouro;
		this.numero = numero;
		this.complemento = complemento;
		this.bairro = bairro;
		this.cidade = cidade;
		this.uf = uf;
		this.cep = cep;
	}

	public static Endereco of(
			String logradouro,
			String numero,
			String complemento,
			String bairro,
			String cidade,
			String uf,
			String cep) {
		requireText(logradouro, "logradouro");
		requireText(numero, "numero");
		requireText(bairro, "bairro");
		requireText(cidade, "cidade");
		requireText(uf, "uf");
		requireText(cep, "cep");

		String ufNormalizado = uf.trim().toUpperCase();
		if (ufNormalizado.length() != 2) {
			throw new DomainException("uf deve conter 2 caracteres");
		}

		String cepNormalizado = cep.replaceAll("\\D", "");
		if (cepNormalizado.length() != 8) {
			throw new DomainException("cep deve conter 8 dígitos");
		}

		return new Endereco(
				logradouro.trim(),
				numero.trim(),
				complemento == null || complemento.isBlank() ? null : complemento.trim(),
				bairro.trim(),
				cidade.trim(),
				ufNormalizado,
				cepNormalizado);
	}

	private static void requireText(String value, String field) {
		if (value == null || value.isBlank()) {
			throw new DomainException(field + " é obrigatório");
		}
	}

	public String logradouroMascarado() {
		if (logradouro.length() <= 3) {
			return "***";
		}
		return logradouro.substring(0, 3) + "***";
	}
}
