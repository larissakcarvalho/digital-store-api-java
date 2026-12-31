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
                .andExpect(jsonPath("$[2].emPromocao").value(false));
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
