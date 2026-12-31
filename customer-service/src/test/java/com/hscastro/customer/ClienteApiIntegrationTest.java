package com.hscastro.customer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hscastro.customer.domain.entities.StatusCliente;
import com.hscastro.customer.infrastructure.persistence.ClienteJpaEntity;
import com.hscastro.customer.infrastructure.persistence.ClienteJpaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
class ClienteApiIntegrationTest {

	@Container
	@SuppressWarnings("resource")
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
			.withDatabaseName("customer_service")
			.withUsername("customer")
			.withPassword("customer");

	@DynamicPropertySource
	static void datasourceProps(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
	}

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ClienteJpaRepository clienteJpaRepository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void deveCadastrarConsultarAplicarUnicidadeEMascaramento() throws Exception {
		String body = """
				{
				  "tipoPessoa": "PF",
				  "documento": "529.982.247-25",
				  "nome": "Maria Silva",
				  "dataNascimento": "1990-05-20",
				  "endereco": {
				    "logradouro": "Rua das Flores",
				    "numero": "100",
				    "bairro": "Centro",
				    "cidade": "São Paulo",
				    "uf": "SP",
				    "cep": "01310-100"
				  },
				  "email": "maria.silva@email.com",
				  "telefone": "11987654321",
				  "status": "ACTIVE"
				}
				""";

		String locationBody = mockMvc.perform(post("/v1/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Correlation-Id", "it-corr-1")
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(header().string("X-Correlation-Id", "it-corr-1"))
				.andExpect(jsonPath("$.documento").value("***.982.***-25"))
				.andExpect(jsonPath("$.email").value("m***@email.com"))
				.andExpect(jsonPath("$.telefone").value("***4321"))
				.andExpect(jsonPath("$.endereco.logradouro").value(containsString("***")))
				.andExpect(jsonPath("$.documento").value(not(containsString("52998224725"))))
				.andReturn()
				.getResponse()
				.getContentAsString();

		String id = locationBody.replaceAll("(?s).*\"idCliente\"\\s*:\\s*\"([^\"]+)\".*", "$1");
		ClienteJpaEntity staleVersion = clienteJpaRepository.findById(UUID.fromString(id)).orElseThrow();

		mockMvc.perform(get("/v1/clientes/" + id).header("X-Correlation-Id", "it-corr-2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.idCliente").value(id))
				.andExpect(jsonPath("$.documento").value("***.982.***-25"));

		mockMvc.perform(get("/v1/clientes/" + id + "/elegibilidade")
						.header("X-Correlation-Id", "it-elegibilidade"))
				.andExpect(status().isOk())
				.andExpect(header().string("X-Correlation-Id", "it-elegibilidade"))
				.andExpect(jsonPath("$.elegivel").value(true))
				.andExpect(jsonPath("$.motivo.codigo").value("APTO_PARA_NOVOS_CONTRATOS"))
				.andExpect(jsonPath("$.status").value("ACTIVE"));

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/clientes/" + id + "/status")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Correlation-Id", "it-status-1")
						.header("X-Causation-Id", "request-123")
						.content("""
								{"status":"BLOCKED","motivo":"RISK_REVIEW"}
								"""))
				.andExpect(status().isOk())
				.andExpect(header().string("X-Correlation-Id", "it-status-1"))
				.andExpect(jsonPath("$.idCliente").value(id))
				.andExpect(jsonPath("$.status").value("BLOCKED"));

		staleVersion.setStatus(StatusCliente.PENDING_KYC);
		assertThrows(
				OptimisticLockingFailureException.class,
				() -> clienteJpaRepository.saveAndFlush(staleVersion));
		assertEquals("BLOCKED", jdbcTemplate.queryForObject(
				"SELECT status FROM clientes WHERE id = ?::uuid",
				String.class,
				id));

		mockMvc.perform(get("/v1/clientes/" + id + "/elegibilidade"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.elegivel").value(false))
				.andExpect(jsonPath("$.motivo.codigo").value("CLIENTE_BLOQUEADO"))
				.andExpect(jsonPath("$.status").value("BLOCKED"));

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/clientes/" + id + "/status")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"status":"BLOCKED","motivo":"RISK_REVIEW"}
								"""))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.codigo").value("DOMAIN_RULE_VIOLATION"));

		mockMvc.perform(get("/v1/clientes/00000000-0000-0000-0000-000000000099/elegibilidade"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("CLIENTE_NAO_ENCONTRADO"));

		String payload = jdbcTemplate.queryForObject(
				"SELECT payload::text FROM outbox_events WHERE aggregate_id = ?::uuid",
				String.class,
				id);
		JsonNode payloadJson = new ObjectMapper().readTree(payload);
		assertEquals(id, payloadJson.path("id_cliente").asText());
		assertEquals("ACTIVE", payloadJson.path("status_anterior").asText());
		assertEquals("BLOCKED", payloadJson.path("status_novo").asText());
		assertEquals("RISK_REVIEW", payloadJson.path("motivo").asText());
		assertEquals(4, payloadJson.size());
		assertFalse(payload.contains("52998224725"));
		assertFalse(payload.contains("Rua das Flores"));
		assertEquals("it-status-1", jdbcTemplate.queryForObject(
				"SELECT correlation_id FROM outbox_events WHERE aggregate_id = ?::uuid",
				String.class,
				id));
		assertEquals("request-123", jdbcTemplate.queryForObject(
				"SELECT causation_id FROM outbox_events WHERE aggregate_id = ?::uuid",
				String.class,
				id));
		assertEquals(id, jdbcTemplate.queryForObject(
				"SELECT partition_key FROM outbox_events WHERE aggregate_id = ?::uuid",
				String.class,
				id));
		assertEquals(1L, jdbcTemplate.queryForObject(
				"SELECT version FROM clientes WHERE id = ?::uuid",
				Long.class,
				id));

		mockMvc.perform(post("/v1/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Correlation-Id", "it-corr-3")
						.content(body))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("DOCUMENTO_DUPLICADO"));

		mockMvc.perform(get("/v1/clientes/00000000-0000-0000-0000-000000000099")
						.header("X-Correlation-Id", "it-corr-4"))
				.andExpect(status().isNotFound());
	}

	@Test
	void deveFazerRollbackDoStatusQuandoOutboxFalha() throws Exception {
		String body = """
				{
				  "tipoPessoa": "PF",
				  "documento": "111.444.777-35",
				  "nome": "João Silva",
				  "dataNascimento": "1988-03-12",
				  "endereco": {
				    "logradouro": "Rua Nova",
				    "numero": "12",
				    "bairro": "Centro",
				    "cidade": "São Paulo",
				    "uf": "SP",
				    "cep": "01310-100"
				  },
				  "status": "ACTIVE"
				}
				""";

		String response = mockMvc.perform(post("/v1/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		String id = response.replaceAll("(?s).*\"idCliente\"\\s*:\\s*\"([^\"]+)\".*", "$1");

		mockMvc.perform(MockMvcRequestBuilders.patch("/v1/clientes/" + id + "/status")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Correlation-Id", "rollback-corr")
						.header("X-Causation-Id", "c".repeat(256))
						.content("""
								{"status":"BLOCKED","motivo":"RISK_REVIEW"}
								"""))
				.andExpect(status().isInternalServerError());

		assertEquals("ACTIVE", jdbcTemplate.queryForObject(
				"SELECT status FROM clientes WHERE id = ?::uuid",
				String.class,
				id));
		assertEquals(0L, jdbcTemplate.queryForObject(
				"SELECT count(*) FROM outbox_events WHERE aggregate_id = ?::uuid",
				Long.class,
				id));
	}

	@Test
	void deveRetornar422ParaCpfInvalido() throws Exception {
		String body = """
				{
				  "tipoPessoa": "PF",
				  "documento": "529.982.247-24",
				  "nome": "Maria Silva",
				  "dataNascimento": "1990-05-20",
				  "endereco": {
				    "logradouro": "Rua das Flores",
				    "numero": "100",
				    "bairro": "Centro",
				    "cidade": "São Paulo",
				    "uf": "SP",
				    "cep": "01310-100"
				  }
				}
				""";

		mockMvc.perform(post("/v1/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.codigo").value("DOMAIN_RULE_VIOLATION"));
	}
}
