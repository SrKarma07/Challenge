package com.account;

import com.account.infraestructure.output.repository.reactive.AccountR2dbcRepository;
import com.account.infraestructure.output.repository.reactive.MovementR2dbcRepository;
import io.r2dbc.spi.ConnectionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.reactive.TransactionalOperator;

/**
 * Test de humo para verificar que el ApplicationContext carga.
 * Mockeamos las dependencias de infraestructura (R2DBC, transaccional, repos)
 * para evitar levantar una BD real en el perfil de test.
 */
@SpringBootTest
@ActiveProfiles("test")
class AccountApplicationTests {

	// --- Infra (mock) ---
	@MockBean
	ConnectionFactory connectionFactory;

	@MockBean
	TransactionalOperator transactionalOperator;

	// --- Repos R2DBC (mock) ---
	@MockBean
	AccountR2dbcRepository accountR2dbcRepository;

	@MockBean
	MovementR2dbcRepository movementR2dbcRepository;

	@Test
	void contextLoads() {
		// Si el contexto arranca, la prueba pasa.
	}
}
