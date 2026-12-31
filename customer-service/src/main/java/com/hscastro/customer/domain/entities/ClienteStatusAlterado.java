package com.hscastro.customer.domain.entities;

import java.util.Objects;
import java.util.UUID;

public record ClienteStatusAlterado(
		UUID idCliente,
		StatusCliente statusAnterior,
		StatusCliente statusNovo,
		MotivoAlteracaoStatus motivo,
		String correlationId,
		String causationId) {

	public ClienteStatusAlterado {
		Objects.requireNonNull(idCliente, "idCliente é obrigatório");
		Objects.requireNonNull(statusAnterior, "statusAnterior é obrigatório");
		Objects.requireNonNull(statusNovo, "statusNovo é obrigatório");
		Objects.requireNonNull(motivo, "motivo é obrigatório");
	}
}
