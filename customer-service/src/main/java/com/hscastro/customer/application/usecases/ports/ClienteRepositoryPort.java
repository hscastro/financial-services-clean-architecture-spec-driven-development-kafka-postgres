package com.hscastro.customer.application.usecases.ports;

import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Documento;

import java.util.Optional;
import java.util.UUID;

public interface ClienteRepositoryPort {

	Cliente salvar(Cliente cliente);

	Optional<Cliente> buscarPorId(UUID id);

	boolean existePorDocumento(Documento documento);
}
