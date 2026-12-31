package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.application.usecases.AlterarStatusClienteCommand;
import com.hscastro.customer.application.usecases.AlterarStatusClienteUseCase;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.interfaces.adapters.dto.AlterarStatusRequest;
import com.hscastro.customer.interfaces.adapters.dto.StatusClienteResponse;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/clientes/{id}/status")
@RequiredArgsConstructor
public class StatusClienteController {

	public static final String CAUSATION_HEADER = "X-Causation-Id";

	private final AlterarStatusClienteUseCase alterarStatusClienteUseCase;

	@PatchMapping
	public ResponseEntity<StatusClienteResponse> alterar(
			@PathVariable("id") UUID id,
			@Valid @RequestBody AlterarStatusRequest request,
			@RequestHeader(value = ClienteController.CORRELATION_HEADER, required = false) String correlationId,
			@RequestHeader(value = CAUSATION_HEADER, required = false) String causationId) {
		String correlation = ClienteController.resolveCorrelationId(correlationId);
		Cliente cliente = alterarStatusClienteUseCase.executar(new AlterarStatusClienteCommand(
				id,
				request.status(),
				request.motivo(),
				correlation,
				causationId));
		return ResponseEntity.ok()
				.header(ClienteController.CORRELATION_HEADER, correlation)
				.body(ClienteStatusPresenter.toStatusResponse(cliente));
	}
}
