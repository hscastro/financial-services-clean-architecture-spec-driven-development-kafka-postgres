package com.hscastro.customer.application.usecases.ports;

import com.hscastro.customer.domain.entities.ClienteStatusAlterado;

public interface OutboxPort {

	void registrar(ClienteStatusAlterado evento);
}
