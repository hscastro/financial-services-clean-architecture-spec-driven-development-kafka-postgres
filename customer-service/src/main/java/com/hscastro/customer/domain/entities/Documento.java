package com.hscastro.customer.domain.entities;

import java.util.Objects;

import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
public final class Documento {

	private final String valor;
	private final TipoPessoa tipoPessoa;

	private Documento(String valor, TipoPessoa tipoPessoa) {
		this.valor = valor;
		this.tipoPessoa = tipoPessoa;
	}

	public static Documento of(String documentoBruto, TipoPessoa tipoPessoa) {
		Objects.requireNonNull(tipoPessoa, "tipoPessoa é obrigatório");
		if (documentoBruto == null || documentoBruto.isBlank()) {
			throw new DomainException("documento é obrigatório");
		}

		String normalizado = normalizar(documentoBruto);
		validarFormato(normalizado, tipoPessoa);
		validarDigitoVerificador(normalizado, tipoPessoa);
		return new Documento(normalizado, tipoPessoa);
	}

	public static String normalizar(String documentoBruto) {
		return documentoBruto.replaceAll("\\D", "");
	}

	private static void validarFormato(String digitos, TipoPessoa tipoPessoa) {
		int esperado = tipoPessoa == TipoPessoa.PF ? 11 : 14;
		if (digitos.length() != esperado) {
			throw new DomainException(
					tipoPessoa == TipoPessoa.PF
							? "CPF deve conter 11 dígitos"
							: "CNPJ deve conter 14 dígitos");
		}
		if (digitos.chars().distinct().count() == 1) {
			throw new DomainException(
					tipoPessoa == TipoPessoa.PF ? "CPF inválido" : "CNPJ inválido");
		}
	}

	private static void validarDigitoVerificador(String digitos, TipoPessoa tipoPessoa) {
		boolean valido = tipoPessoa == TipoPessoa.PF
				? validarCpf(digitos)
				: validarCnpj(digitos);
		if (!valido) {
			throw new DomainException(
					tipoPessoa == TipoPessoa.PF ? "CPF inválido" : "CNPJ inválido");
		}
	}

	private static boolean validarCpf(String cpf) {
		int d1 = calcularDigito(cpf.substring(0, 9), new int[]{10, 9, 8, 7, 6, 5, 4, 3, 2});
		int d2 = calcularDigito(cpf.substring(0, 9) + d1, new int[]{11, 10, 9, 8, 7, 6, 5, 4, 3, 2});
		return cpf.equals(cpf.substring(0, 9) + d1 + d2);
	}

	private static boolean validarCnpj(String cnpj) {
		int d1 = calcularDigito(cnpj.substring(0, 12), new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
		int d2 = calcularDigito(cnpj.substring(0, 12) + d1, new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
		return cnpj.equals(cnpj.substring(0, 12) + d1 + d2);
	}

	private static int calcularDigito(String base, int[] pesos) {
		int soma = 0;
		for (int i = 0; i < pesos.length; i++) {
			soma += Character.getNumericValue(base.charAt(i)) * pesos[i];
		}
		int resto = soma % 11;
		return resto < 2 ? 0 : 11 - resto;
	}

	public String mascarado() {
		if (tipoPessoa == TipoPessoa.PF) {
			return "***." + valor.substring(3, 6) + ".***-" + valor.substring(9);
		}
		return "**.***.***/" + valor.substring(8, 12) + "-" + valor.substring(12);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Documento that)) {
			return false;
		}
		return valor.equals(that.valor) && tipoPessoa == that.tipoPessoa;
	}

	@Override
	public int hashCode() {
		return Objects.hash(valor, tipoPessoa);
	}

	@Override
	public String toString() {
		return mascarado();
	}
}
