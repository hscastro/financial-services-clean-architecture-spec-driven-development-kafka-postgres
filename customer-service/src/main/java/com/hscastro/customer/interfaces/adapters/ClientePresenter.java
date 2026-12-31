package com.hscastro.customer.interfaces.adapters;

import com.hscastro.customer.domain.entities.Cliente;
import com.hscastro.customer.domain.entities.Endereco;
import com.hscastro.customer.interfaces.adapters.dto.ClienteResponse;
import com.hscastro.customer.interfaces.adapters.dto.EnderecoResponse;

public final class ClientePresenter {

	private ClientePresenter() {
	}

	public static ClienteResponse toMaskedResponse(Cliente cliente) {
		Endereco endereco = cliente.endereco();
		return new ClienteResponse(
				cliente.id(),
				cliente.tipoPessoa(),
				cliente.documento().mascarado(),
				cliente.nome(),
				cliente.dataNascimento(),
				cliente.dataConstituicao(),
				cliente.razaoSocial(),
				cliente.nomeFantasia(),
				new EnderecoResponse(
						endereco.logradouroMascarado(),
						endereco.numero(),
						endereco.complemento(),
						endereco.bairro(),
						endereco.cidade(),
						endereco.uf(),
						endereco.cep()),
				mascararEmail(cliente.email()),
				mascararTelefone(cliente.telefone()),
				cliente.status(),
				cliente.criadoEm());
	}

	static String mascararEmail(String email) {
		if (email == null || email.isBlank()) {
			return email;
		}
		int at = email.indexOf('@');
		if (at <= 1) {
			return "***" + email.substring(Math.max(at, 0));
		}
		return email.charAt(0) + "***" + email.substring(at);
	}

	static String mascararTelefone(String telefone) {
		if (telefone == null || telefone.isBlank()) {
			return telefone;
		}
		String digits = telefone.replaceAll("\\D", "");
		if (digits.length() < 4) {
			return "***";
		}
		return "***" + digits.substring(digits.length() - 4);
	}
}
