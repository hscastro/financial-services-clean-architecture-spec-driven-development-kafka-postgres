package com.hscastro.customer.application.usecases;

import com.hscastro.customer.domain.entities.MotivoAlteracaoStatus;
import com.hscastro.customer.domain.entities.StatusCliente;

import java.util.UUID;

public record AlterarStatusClienteCommand(
		UUID idCliente,
		StatusCliente status,
		MotivoAlteracaoStatus motivo,
		String correlationId,
		String causationId) {
}
