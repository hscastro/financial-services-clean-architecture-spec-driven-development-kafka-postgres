package com.hscastro.customer.domain.entities;

public enum MotivoElegibilidade {
	APTO_PARA_NOVOS_CONTRATOS(
			"APTO_PARA_NOVOS_CONTRATOS",
			"Cliente ativo e apto para novos contratos"),
	KYC_PENDENTE(
			"KYC_PENDENTE",
			"Validação de identidade pendente"),
	CLIENTE_BLOQUEADO(
			"CLIENTE_BLOQUEADO",
			"Cliente bloqueado para novos contratos");

	private final String codigo;
	private final String descricao;

	MotivoElegibilidade(String codigo, String descricao) {
		this.codigo = codigo;
		this.descricao = descricao;
	}

	public String codigo() {
		return codigo;
	}

	public String descricao() {
		return descricao;
	}
}
