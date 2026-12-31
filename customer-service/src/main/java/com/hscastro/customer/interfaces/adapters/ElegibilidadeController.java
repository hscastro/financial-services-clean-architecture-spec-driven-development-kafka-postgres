package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.application.usecases.AvaliarElegibilidadeUseCase;
import com.hscastro.customer.domain.entities.Elegibilidade;
import com.hscastro.customer.interfaces.adapters.dto.ElegibilidadeResponse;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/clientes/{id}/elegibilidade")
@RequiredArgsConstructor
public class ElegibilidadeController {

	private final AvaliarElegibilidadeUseCase avaliarElegibilidadeUseCase;

	@GetMapping
	public ResponseEntity<ElegibilidadeResponse> avaliar(
			@PathVariable("id") UUID id,
			@RequestHeader(value = ClienteController.CORRELATION_HEADER, required = false) String correlationId) {
		String correlation = ClienteController.resolveCorrelationId(correlationId);
		Elegibilidade elegibilidade = avaliarElegibilidadeUseCase.executar(id);
		return ResponseEntity.ok()
				.header(ClienteController.CORRELATION_HEADER, correlation)
				.body(ClienteStatusPresenter.toElegibilidadeResponse(elegibilidade));
	}
}
