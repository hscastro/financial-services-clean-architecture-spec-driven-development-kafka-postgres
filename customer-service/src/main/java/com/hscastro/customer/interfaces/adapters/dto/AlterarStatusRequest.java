package com.hscastro.customer.interfaces.adapters.dto;

import com.hscastro.customer.domain.entities.MotivoAlteracaoStatus;
import com.hscastro.customer.domain.entities.StatusCliente;

import jakarta.validation.constraints.NotNull;

public record AlterarStatusRequest(
		@NotNull StatusCliente status,
		@NotNull MotivoAlteracaoStatus motivo) {
}
