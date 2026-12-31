package com.hscastro.customer.domain.entities;

import java.util.Objects;

public record Elegibilidade(
		boolean elegivel,
		MotivoElegibilidade motivo,
		StatusCliente status) {

	public static Elegibilidade avaliar(StatusCliente status) {
		Objects.requireNonNull(status, "status é obrigatório");
		return switch (status) {
			case ACTIVE -> new Elegibilidade(
					true,
					MotivoElegibilidade.APTO_PARA_NOVOS_CONTRATOS,
					status);
			case PENDING_KYC -> new Elegibilidade(
					false,
					MotivoElegibilidade.KYC_PENDENTE,
					status);
			case BLOCKED -> new Elegibilidade(
					false,
					MotivoElegibilidade.CLIENTE_BLOQUEADO,
					status);
		};
	}
}
