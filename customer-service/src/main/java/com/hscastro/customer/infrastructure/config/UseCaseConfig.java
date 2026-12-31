package com.hscastro.customer.infrastructure.config;

import com.hscastro.customer.application.usecases.CadastrarClienteUseCase;
import com.hscastro.customer.application.usecases.ConsultarClienteUseCase;
import com.hscastro.customer.application.usecases.AvaliarElegibilidadeUseCase;
import com.hscastro.customer.application.usecases.AlterarStatusClienteUseCase;
import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.application.usecases.ports.OutboxPort;
import com.hscastro.customer.application.usecases.ports.UnitOfWorkPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

	@Bean
	public CadastrarClienteUseCase cadastrarClienteUseCase(ClienteRepositoryPort clienteRepositoryPort) {
		return new CadastrarClienteUseCase(clienteRepositoryPort);
	}

	@Bean
	public ConsultarClienteUseCase consultarClienteUseCase(ClienteRepositoryPort clienteRepositoryPort) {
		return new ConsultarClienteUseCase(clienteRepositoryPort);
	}

	@Bean
	public AvaliarElegibilidadeUseCase avaliarElegibilidadeUseCase(
			ClienteRepositoryPort clienteRepositoryPort) {
		return new AvaliarElegibilidadeUseCase(clienteRepositoryPort);
	}

	@Bean
	public AlterarStatusClienteUseCase alterarStatusClienteUseCase(
			ClienteRepositoryPort clienteRepositoryPort,
			OutboxPort outboxPort,
			UnitOfWorkPort unitOfWorkPort) {
		return new AlterarStatusClienteUseCase(clienteRepositoryPort, outboxPort, unitOfWorkPort);
	}
}
