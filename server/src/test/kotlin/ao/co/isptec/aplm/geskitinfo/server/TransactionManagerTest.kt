package ao.co.isptec.aplm.geskitinfo.server

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.PlatformTransactionManager

@SpringBootTest
@ActiveProfiles("test")
class TransactionManagerTest {

    @Autowired
    lateinit var transactionManager: PlatformTransactionManager

    @Test
    fun `gestor de transacoes e JPA`() {
        assertThat(transactionManager.javaClass.name).contains("JpaTransactionManager")
    }
}
