package com.hscastro.customer.application.usecases;

public class DocumentoDuplicadoException extends RuntimeException {

	public DocumentoDuplicadoException(String message) {
		super(message);
	}
}
