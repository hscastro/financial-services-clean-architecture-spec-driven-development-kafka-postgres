package com.hscastro.customer.interfaces.adapters.dto;

import com.hscastro.customer.domain.entities.StatusCliente;

import java.util.UUID;

public record StatusClienteResponse(UUID idCliente, StatusCliente status) {
}
