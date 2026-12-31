package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Elegibilidade;
import com.hscastro.customer.interfaces.adapters.dto.ElegibilidadeResponse;
import com.hscastro.customer.interfaces.adapters.dto.MotivoElegibilidadeResponse;
import com.hscastro.customer.interfaces.adapters.dto.StatusClienteResponse;

public final class ClienteStatusPresenter {

	private ClienteStatusPresenter() {
	}

	public static ElegibilidadeResponse toElegibilidadeResponse(Elegibilidade elegibilidade) {
		return new ElegibilidadeResponse(
				elegibilidade.elegivel(),
				new MotivoElegibilidadeResponse(
						elegibilidade.motivo().codigo(),
						elegibilidade.motivo().descricao()),
				elegibilidade.status());
	}

	public static StatusClienteResponse toStatusResponse(Cliente cliente) {
		return new StatusClienteResponse(cliente.id(), cliente.status());
	}
}
