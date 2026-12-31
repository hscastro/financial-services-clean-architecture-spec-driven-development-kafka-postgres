package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.application.usecases.ports.ClienteRepositoryPort;
import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Documento;
import com.hscastro.customer.infrastructure.persistence.ClienteJpaRepository;
import com.hscastro.customer.infrastructure.persistence.ClienteMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClienteRepositoryGateway implements ClienteRepositoryPort {

	private final ClienteJpaRepository jpaRepository;

	@Override
	@Transactional
	public Cliente salvar(Cliente cliente) {
		return ClienteMapper.toDomain(jpaRepository.save(ClienteMapper.toJpa(cliente)));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Cliente> buscarPorId(UUID id) {
		return jpaRepository.findById(id).map(ClienteMapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existePorDocumento(Documento documento) {
		return jpaRepository.existsByDocumento(documento.valor());
	}
}
