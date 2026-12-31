package com.hscastro.customer.infrastructure.transaction;

import com.hscastro.customer.application.usecases.ports.UnitOfWorkPort;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SpringUnitOfWork implements UnitOfWorkPort {

	@Override
	@Transactional
	public <T> T executar(Supplier<T> operacao) {
		return Objects.requireNonNull(operacao, "operacao é obrigatória").get();
	}
}
