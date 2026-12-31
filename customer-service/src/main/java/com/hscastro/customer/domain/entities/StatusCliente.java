package com.hscastro.customer.domain.entities;

import java.util.EnumSet;
import java.util.Set;

public enum StatusCliente {
	PENDING_KYC,
	ACTIVE,
	BLOCKED;

	private static final Set<StatusCliente> STATUS_INICIAL_PERMITIDOS =
			EnumSet.of(PENDING_KYC, ACTIVE);

	public static boolean isStatusInicialPermitido(StatusCliente status) {
		return status != null && STATUS_INICIAL_PERMITIDOS.contains(status);
	}

	public boolean podeTransicionarPara(StatusCliente novoStatus) {
		if (novoStatus == null || this == novoStatus) {
			return false;
		}
		return switch (this) {
			case PENDING_KYC -> novoStatus == ACTIVE || novoStatus == BLOCKED;
			case ACTIVE -> novoStatus == BLOCKED || novoStatus == PENDING_KYC;
			case BLOCKED -> novoStatus == ACTIVE || novoStatus == PENDING_KYC;
		};
	}
}
