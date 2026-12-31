package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.application.usecases.ClienteNaoEncontradoException;
import com.hscastro.customer.application.usecases.DocumentoDuplicadoException;
import com.hscastro.customer.domain.entities.DomainException;
import com.hscastro.customer.interfaces.adapters.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {

	private final ApiExceptionHandler handler = new ApiExceptionHandler();
	private final ServletWebRequest request = new ServletWebRequest(new MockHttpServletRequest());

	@Test
	void deveMapearErrosDeBorda() {
		assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
				handler.handleDomain(new DomainException("x"), request).getStatusCode());
		assertEquals(HttpStatus.CONFLICT,
				handler.handleDuplicado(new DocumentoDuplicadoException("dup"), request).getStatusCode());
		assertEquals(HttpStatus.NOT_FOUND,
				handler.handleNotFound(new ClienteNaoEncontradoException(UUID.randomUUID()), request).getStatusCode());
		assertEquals(HttpStatus.CONFLICT,
				handler.handleIntegrity(new DataIntegrityViolationException(
						"uk",
						new ConstraintViolationException("uk", new SQLException(), "uk_clientes_documento")),
						request).getStatusCode());
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
				handler.handleIntegrity(new DataIntegrityViolationException("outbox failure"), request)
						.getStatusCode());
		ResponseEntity<ErrorResponse> conflict = handler.handleOptimisticLock(
				new OptimisticLockingFailureException("stale version"),
				request);
		assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
		assertEquals("STATUS_CONFLICT", conflict.getBody().codigo());

		HttpInputMessage input = new MockHttpInputMessage("{}".getBytes(StandardCharsets.UTF_8));
		assertEquals(HttpStatus.BAD_REQUEST,
				handler.handleUnreadable(new HttpMessageNotReadableException("bad", input), request).getStatusCode());

		ResponseEntity<ErrorResponse> generic = handler.handleGeneric(new RuntimeException("boom"), request);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, generic.getStatusCode());
		assertEquals("INTERNAL_ERROR", generic.getBody().codigo());
	}
}
