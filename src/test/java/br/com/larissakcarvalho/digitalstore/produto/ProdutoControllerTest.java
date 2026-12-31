package br.com.larissakcarvalho.digitalstore.produto;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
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
 *
 * <p>{@code @Transactional} na classe: cada teste roda numa transação que é
 * desfeita (rollback) no fim. É o que permite testar criar/editar/excluir sem
 * um teste sujar o catálogo do outro — todo mundo enxerga os mesmos 8
 * produtos semeados, independente da ordem de execução.
 *
 * <p>Escrita exige token de admin (etapa de JWT): cada teste de CRUD faz
 * login de verdade com o admin de teste antes de chamar a rota.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProdutoControllerTest {

    /** JSON válido de produto novo, reaproveitado pelos testes de escrita. */
    private static final String PRODUTO_NOVO = """
            {
              "nome": "Boné Trucker",
              "slug": "bone-trucker",
              "descricao": "Aba curva e tela respirável.",
              "preco": 79.90,
              "precoComDesconto": 59.90,
              "estoque": 25,
              "imagem": "/bone-trucker.jpeg",
              "tamanhos": ["U"]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    /**
     * Token do admin de teste (semeado por app.admin.* nas propriedades de
     * teste). Desde a etapa de JWT, escrita sem token de admin é barrada —
     * então os testes de CRUD entram pela porta da frente: login de verdade.
     */
    private String tokenAdmin() throws Exception {
        String resposta = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\","
                                + "\"senha\":\"senha-do-admin-de-teste\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        // Extrai o token do JSON {"token":"..."} sem biblioteca nova.
        return resposta.split("\"")[3];
    }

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

    @Test
    void criarDevolve201ComLocationEProdutoNoCorpo() throws Exception {
        mockMvc.perform(post("/produtos").header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUTO_NOVO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/produtos/")))
                .andExpect(jsonPath("$.slug").value("bone-trucker"))
                .andExpect(jsonPath("$.emPromocao").value(true))
                .andExpect(jsonPath("$.tamanhos[0]").value("U"));
    }

    @Test
    void criarComSlugRepetidoDevolve409() throws Exception {
        // tenis-urban-classic já existe no seed: slug único barra com conflito.
        String repetido = PRODUTO_NOVO.replace("bone-trucker", "tenis-urban-classic");
        mockMvc.perform(post("/produtos").header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(repetido))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem")
                        .value("Já existe um produto com o slug: tenis-urban-classic"));
    }

    @Test
    void criarComDadosInvalidosDevolve400ComCampos() throws Exception {
        // Nome em branco, slug fora do padrão, preço negativo, estoque negativo:
        // o @Valid aponta todos os campos de uma vez.
        String invalido = """
                {
                  "nome": "",
                  "slug": "Slug Inválido!",
                  "preco": -10,
                  "estoque": -1
                }
                """;
        mockMvc.perform(post("/produtos").header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.slug").exists())
                .andExpect(jsonPath("$.campos.preco").exists())
                .andExpect(jsonPath("$.campos.estoque").exists());
    }

    @Test
    void criarComDescontoMaiorQuePrecoDevolve400() throws Exception {
        // Campo a campo está tudo válido; quem barra é a regra cruzada do serviço.
        String descontoErrado = PRODUTO_NOVO.replace("59.90", "99.90");
        mockMvc.perform(post("/produtos").header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(descontoErrado))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem")
                        .value("precoComDesconto deve ser menor que preco"));
    }

    @Test
    void atualizarMantendoOProprioSlugFunciona() throws Exception {
        String edicao = """
                {
                  "nome": "Tênis Urban Classic Edição Nova",
                  "slug": "tenis-urban-classic",
                  "descricao": "O clássico, revisitado.",
                  "preco": 419.90,
                  "precoComDesconto": 0,
                  "estoque": 7,
                  "imagem": "/produc-image-4.jpeg",
                  "tamanhos": ["40", "41", "42"]
                }
                """;
        mockMvc.perform(put("/produtos/1").header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(edicao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Tênis Urban Classic Edição Nova"))
                .andExpect(jsonPath("$.emPromocao").value(false))
                .andExpect(jsonPath("$.estoque").value(7))
                .andExpect(jsonPath("$.tamanhos.length()").value(3));
    }

    @Test
    void atualizarTomandoSlugDeOutroDevolve409() throws Exception {
        String edicao = PRODUTO_NOVO.replace("bone-trucker", "tenis-runner-pro");
        mockMvc.perform(put("/produtos/1").header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(edicao))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem")
                        .value("Já existe um produto com o slug: tenis-runner-pro"));
    }

    @Test
    void atualizarIdInexistenteDevolve404() throws Exception {
        mockMvc.perform(put("/produtos/999").header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUTO_NOVO))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirDevolve204ESomeDoCatalogo() throws Exception {
        mockMvc.perform(delete("/produtos/1").header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/produtos/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirIdInexistenteDevolve404() throws Exception {
        mockMvc.perform(delete("/produtos/999").header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isNotFound());
    }
}
