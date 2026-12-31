package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.application.usecases.ClienteNaoEncontradoException;
import com.hscastro.customer.application.usecases.DocumentoDuplicadoException;
import com.hscastro.customer.domain.entities.DomainException;
import com.hscastro.customer.interfaces.adapters.dto.ErrorResponse;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(DomainException.class)
	public ResponseEntity<ErrorResponse> handleDomain(DomainException ex, WebRequest request) {
		return build(HttpStatus.UNPROCESSABLE_ENTITY, "DOMAIN_RULE_VIOLATION", ex.getMessage(), request);
	}

	@ExceptionHandler(DocumentoDuplicadoException.class)
	public ResponseEntity<ErrorResponse> handleDuplicado(DocumentoDuplicadoException ex, WebRequest request) {
		return build(HttpStatus.CONFLICT, "DOCUMENTO_DUPLICADO", ex.getMessage(), request);
	}

	@ExceptionHandler(ClienteNaoEncontradoException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(ClienteNaoEncontradoException ex, WebRequest request) {
		return build(HttpStatus.NOT_FOUND, "CLIENTE_NAO_ENCONTRADO", ex.getMessage(), request);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException ex, WebRequest request) {
		if (hasConstraint(ex, "uk_clientes_documento")) {
			return build(
					HttpStatus.CONFLICT,
					"DOCUMENTO_DUPLICADO",
					"Já existe cliente com o documento informado",
					request);
		}
		return build(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"PERSISTENCE_ERROR",
				"Falha ao persistir os dados",
				request);
	}

	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ResponseEntity<ErrorResponse> handleOptimisticLock(
			OptimisticLockingFailureException ex,
			WebRequest request) {
		return build(
				HttpStatus.CONFLICT,
				"STATUS_CONFLICT",
				"Cliente alterado por outra operação; consulte o status atual e tente novamente",
				request);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
		String mensagem = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.collect(Collectors.joining("; "));
		return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", mensagem, request);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex, WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Corpo da requisição inválido", request);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, WebRequest request) {
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Erro interno inesperado", request);
	}

	private static ResponseEntity<ErrorResponse> build(
			HttpStatus status,
			String codigo,
			String mensagem,
			WebRequest request) {
		String correlationId = request.getHeader(ClienteController.CORRELATION_HEADER);
		ErrorResponse body = new ErrorResponse(codigo, mensagem, correlationId, Instant.now());
		ResponseEntity.BodyBuilder builder = ResponseEntity.status(status);
		if (correlationId != null && !correlationId.isBlank()) {
			builder.header(ClienteController.CORRELATION_HEADER, correlationId);
		}
		return builder.body(body);
	}

	private static boolean hasConstraint(Throwable exception, String constraintName) {
		Throwable cause = exception;
		while (cause != null) {
			if (cause instanceof ConstraintViolationException violation
					&& constraintName.equalsIgnoreCase(violation.getConstraintName())) {
				return true;
			}
			cause = cause.getCause();
		}
		return false;
	}
}
