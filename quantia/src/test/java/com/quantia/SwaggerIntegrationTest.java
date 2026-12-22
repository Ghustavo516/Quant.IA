package com.quantia;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:documentacao;MODE=MySQL;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "quantia.api.enabled=true",
            "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.jpa.show-sql=false",
            "spring.ai.ollama.chat.model=qwen3:1.7b",
            "telegram.enabled=false"
        })
class SwaggerIntegrationTest {
    @Autowired private WebApplicationContext context;

    @Test
    void publicaDocumentacaoDaApiAtual() throws Exception {
        MockMvc mvc = webAppContextSetup(context).build();
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/meu-usuario'].get").exists())
                .andExpect(jsonPath("$.paths['/v1/minhas-carteiras'].get").exists());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v1/minhas-carteiras")).andExpect(status().isBadRequest());
    }
}
