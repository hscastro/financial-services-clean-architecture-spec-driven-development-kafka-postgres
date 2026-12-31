package com.hscastro.customer.infrastructure.persistence;

import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Documento;
import com.hscastro.customer.domain.entities.Endereco;

public final class ClienteMapper {

	private ClienteMapper() {
	}

	public static ClienteJpaEntity toJpa(Cliente cliente) {
		ClienteJpaEntity entity = new ClienteJpaEntity();
		entity.setId(cliente.id());
		entity.setTipoPessoa(cliente.tipoPessoa());
		entity.setDocumento(cliente.documento().valor());
		entity.setNome(cliente.nome());
		entity.setDataNascimento(cliente.dataNascimento());
		entity.setDataConstituicao(cliente.dataConstituicao());
		entity.setRazaoSocial(cliente.razaoSocial());
		entity.setNomeFantasia(cliente.nomeFantasia());
		entity.setLogradouro(cliente.endereco().logradouro());
		entity.setNumero(cliente.endereco().numero());
		entity.setComplemento(cliente.endereco().complemento());
		entity.setBairro(cliente.endereco().bairro());
		entity.setCidade(cliente.endereco().cidade());
		entity.setUf(cliente.endereco().uf());
		entity.setCep(cliente.endereco().cep());
		entity.setEmail(cliente.email());
		entity.setTelefone(cliente.telefone());
		entity.setStatus(cliente.status());
		entity.setCriadoEm(cliente.criadoEm());
		entity.setVersion(cliente.version());
		return entity;
	}

	public static Cliente toDomain(ClienteJpaEntity entity) {
		Endereco endereco = Endereco.of(
				entity.getLogradouro(),
				entity.getNumero(),
				entity.getComplemento(),
				entity.getBairro(),
				entity.getCidade(),
				entity.getUf(),
				entity.getCep());

		Documento documento = Documento.of(entity.getDocumento(), entity.getTipoPessoa());

		return Cliente.reconstituir(
				entity.getId(),
				entity.getTipoPessoa(),
				documento,
				entity.getNome(),
				entity.getDataNascimento(),
				entity.getDataConstituicao(),
				entity.getRazaoSocial(),
				entity.getNomeFantasia(),
				endereco,
				entity.getEmail(),
				entity.getTelefone(),
				entity.getStatus(),
				entity.getCriadoEm(),
				entity.getVersion());
	}
}
