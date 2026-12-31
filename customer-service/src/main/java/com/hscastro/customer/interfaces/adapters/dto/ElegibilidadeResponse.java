package com.hscastro.customer.interfaces.adapters.dto;

import com.hscastro.customer.domain.entities.StatusCliente;

public record ElegibilidadeResponse(
		boolean elegivel,
		MotivoElegibilidadeResponse motivo,
		StatusCliente status) {
}
