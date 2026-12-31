package com.hscastro.customer.infrastructure.persistence;

import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.domain.entities.TipoPessoa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
		name = "clientes",
		uniqueConstraints = @UniqueConstraint(name = "uk_clientes_documento", columnNames = "documento"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClienteJpaEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(name = "tipo_pessoa", nullable = false, length = 2)
	private TipoPessoa tipoPessoa;

	@Column(name = "documento", nullable = false, length = 14)
	private String documento;

	@Column(name = "nome", nullable = false, length = 200)
	private String nome;

	@Column(name = "data_nascimento")
	private LocalDate dataNascimento;

	@Column(name = "data_constituicao")
	private LocalDate dataConstituicao;

	@Column(name = "razao_social", length = 200)
	private String razaoSocial;

	@Column(name = "nome_fantasia", length = 200)
	private String nomeFantasia;

	@Column(name = "logradouro", nullable = false, length = 200)
	private String logradouro;

	@Column(name = "numero", nullable = false, length = 30)
	private String numero;

	@Column(name = "complemento", length = 100)
	private String complemento;

	@Column(name = "bairro", nullable = false, length = 100)
	private String bairro;

	@Column(name = "cidade", nullable = false, length = 100)
	private String cidade;

	@Column(name = "uf", nullable = false, length = 2)
	private String uf;

	@Column(name = "cep", nullable = false, length = 8)
	private String cep;

	@Column(name = "email", length = 200)
	private String email;

	@Column(name = "telefone", length = 30)
	private String telefone;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private StatusCliente status;

	@Column(name = "criado_em", nullable = false)
	private Instant criadoEm;

	@Version
	@Column(name = "version", nullable = false)
	private Long version;
}
