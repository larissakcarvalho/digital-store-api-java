package br.com.larissakcarvalho.digitalstore.usuario;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Testes de cadastro, login e da porta que eles fecham: escrita no catálogo
 * sem token é barrada, com token de cliente é barrada, com token de admin
 * passa. É a prova de que o JWT não é enfeite.
 *
 * <p>O admin vem das propriedades de teste ({@code app.admin.*}); clientes
 * nascem pelo cadastro público, igual na loja de verdade.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String cadastrarEObterToken(String email) throws Exception {
        String resposta = mockMvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cliente Teste\",\"email\":\"" + email
                                + "\",\"senha\":\"senha123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        return resposta.split("\"")[3];
    }

    @Test
    void cadastroDevolveTokenEClienteNaoEscreveNoCatalogo() throws Exception {
        String token = cadastrarEObterToken("cliente@teste.local");
        mockMvc.perform(post("/produtos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"slug\":\"x\",\"preco\":10,\"estoque\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void escritaSemTokenEhBarradaEVitrineSeguePublica() throws Exception {
        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"slug\":\"x\",\"preco\":10,\"estoque\":1}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk());
    }

    @Test
    void cadastroComEmailRepetidoDevolve409() throws Exception {
        cadastrarEObterToken("repetido@teste.local");
        mockMvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Outra\",\"email\":\"repetido@teste.local\","
                                + "\"senha\":\"senha123\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void loginComSenhaErradaDevolve401Generico() throws Exception {
        cadastrarEObterToken("login@teste.local");
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"login@teste.local\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos"));
    }

    @Test
    void loginDoAdminDevolveTokenQueEscreve() throws Exception {
        String resposta = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\","
                                + "\"senha\":\"senha-do-admin-de-teste\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = resposta.split("\"")[3];
        mockMvc.perform(post("/produtos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Boné\",\"slug\":\"bone-auth\","
                                + "\"preco\":79.90,\"estoque\":5}"))
                .andExpect(status().isCreated());
    }

    @Test
    void cadastroComDadosInvalidosDevolve400ComCampos() throws Exception {
        mockMvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"nao-e-email\",\"senha\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.email").exists())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void cadastroComSenhaCurtaEh400() throws Exception {
        // Política nova: mínimo de 8 caracteres (antes eram 6).
        mockMvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cliente\",\"email\":\"curta@teste.local\","
                                + "\"senha\":\"1234567\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void corsSoLiberaOrigemDaAllowlist() throws Exception {
        // Front local (padrão da allowlist) lê as respostas no navegador...
        mockMvc.perform(options("/produtos")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin",
                        "http://localhost:4200"));
        // ...origem fora da lista não recebe liberação.
        mockMvc.perform(options("/produtos")
                        .header("Origin", "https://site-qualquer.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
