package com.hscastro.customer.application.usecases.ports;

import java.util.function.Supplier;

public interface UnitOfWorkPort {

	<T> T executar(Supplier<T> operacao);
}
