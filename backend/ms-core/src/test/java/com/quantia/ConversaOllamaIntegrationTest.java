package com.quantia;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "QUANTIA_TEST_OLLAMA", matches = "true")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:conversa;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "telegram.enabled=false", "spring.ai.ollama.chat.model=qwen3:1.7b"
})
class ConversaOllamaIntegrationTest {
    @Autowired private AiConversationPort ia;
    @Autowired private CarteiraUsuarioUseCase carteiras;

    @Test
    void conversaEConsultaCarteiraDoUsuarioComModeloReal() {
        String respostaInicial = ia.conversation(101L, 100L, "Olá! O que você faz?");
        assertNotNull(respostaInicial);
        assertFalse(respostaInicial.isBlank());
        carteiras.criar(101L, "Carteira Aurora");
        carteiras.criar(102L, "Carteira Horizonte");
        String resposta = ia.conversation(101L, 100L, "Quais são as minhas carteiras?");
        assertNotNull(resposta);
        assertTrue(resposta.toLowerCase().contains("aurora"), resposta);
        assertFalse(resposta.toLowerCase().contains("horizonte"), resposta);
    }
}
