package com.hscastro.customer.interfaces.adapters.dto;

import java.time.Instant;

public record ErrorResponse(
		String codigo,
		String mensagem,
		String correlationId,
		Instant timestamp) {
}
