package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.application.usecases.CadastrarClienteCommand;
import com.hscastro.customer.application.usecases.CadastrarClienteUseCase;
import com.hscastro.customer.application.usecases.ConsultarClienteUseCase;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.interfaces.adapters.dto.CadastrarClienteRequest;
import com.hscastro.customer.interfaces.adapters.dto.ClienteResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/clientes")
@RequiredArgsConstructor
public class ClienteController {

	public static final String CORRELATION_HEADER = "X-Correlation-Id";

	private final CadastrarClienteUseCase cadastrarClienteUseCase;
	private final ConsultarClienteUseCase consultarClienteUseCase;

	@PostMapping
	public ResponseEntity<ClienteResponse> cadastrar(
			@Valid @RequestBody CadastrarClienteRequest request,
			@RequestHeader(value = CORRELATION_HEADER, required = false) String correlationId) {
		String correlation = resolveCorrelationId(correlationId);

		Cliente cliente = cadastrarClienteUseCase.executar(toCommand(request, correlation));
		return ResponseEntity.status(HttpStatus.CREATED)
				.header(CORRELATION_HEADER, correlation)
				.body(ClientePresenter.toMaskedResponse(cliente));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ClienteResponse> consultar(
			@PathVariable("id") UUID id,
			@RequestHeader(value = CORRELATION_HEADER, required = false) String correlationId) {
		String correlation = resolveCorrelationId(correlationId);
		Cliente cliente = consultarClienteUseCase.executar(id, correlation);
		return ResponseEntity.ok()
				.header(CORRELATION_HEADER, correlation)
				.body(ClientePresenter.toMaskedResponse(cliente));
	}

	private static CadastrarClienteCommand toCommand(CadastrarClienteRequest request, String correlationId) {
		return new CadastrarClienteCommand(
				request.tipoPessoa(),
				request.documento(),
				request.nome(),
				request.dataNascimento(),
				request.dataConstituicao(),
				request.razaoSocial(),
				request.nomeFantasia(),
				request.endereco().logradouro(),
				request.endereco().numero(),
				request.endereco().complemento(),
				request.endereco().bairro(),
				request.endereco().cidade(),
				request.endereco().uf(),
				request.endereco().cep(),
				request.email(),
				request.telefone(),
				request.status(),
				correlationId);
	}

	public static String resolveCorrelationId(String correlationId) {
		if (correlationId == null || correlationId.isBlank()) {
			return UUID.randomUUID().toString();
		}
		return correlationId.trim();
	}
}
