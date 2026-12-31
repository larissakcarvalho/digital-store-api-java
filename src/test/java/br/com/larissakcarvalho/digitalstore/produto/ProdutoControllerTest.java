package br.com.larissakcarvalho.digitalstore.produto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testes das rotas de produtos com MockMvc — o supertest do mundo Spring:
 * chama a rota de verdade (controller, serviço, repositório, JSON), sem subir
 * servidor nem abrir porta. Roda com {@code mvn test}, o {@code npm test} daqui.
 *
 * <p>Desde a etapa de persistência, os testes rodam contra H2 em memória
 * (configuração em {@code src/test/resources/application.properties}): o
 * schema nasce das entidades, o seed grava os 8 produtos e as rotas leem do
 * banco — ou seja, a suíte prova a persistência junto, sem precisar de MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listarDevolveOsOitoProdutosDeExemplo() throws Exception {
        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].nome").value("Tênis Urban Classic"))
                .andExpect(jsonPath("$[0].emPromocao").value(true))
                .andExpect(jsonPath("$[2].emPromocao").value(false))
                // A grade de tamanhos vem da tabela produto_tamanhos, na ordem.
                .andExpect(jsonPath("$[0].tamanhos[0]").value("38"))
                .andExpect(jsonPath("$[0].tamanhos.length()").value(6));
    }

    @Test
    void detalharDevolveOProdutoPedido() throws Exception {
        mockMvc.perform(get("/produtos/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("tenis-runner-pro"));
    }

    @Test
    void detalharIdInexistenteDevolve404Padronizado() throws Exception {
        mockMvc.perform(get("/produtos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Produto não encontrado: id 999"));
    }
}
