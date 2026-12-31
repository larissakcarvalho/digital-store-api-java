package br.com.larissakcarvalho.digitalstore.produto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de produtos — o equivalente ao {@code src/routes/products.js} +
 * controller da API em Node, juntos numa classe só.
 *
 * <p>{@code @RestController} diz ao Spring: "os métodos desta classe respondem
 * HTTP e o retorno já é o corpo da resposta em JSON". Nada de
 * {@code res.json(...)}: você devolve o objeto e o Jackson serializa.
 * {@code @RequestMapping("/produtos")} fixa o prefixo de todas as rotas daqui.
 *
 * <p>Leitura é vitrine pública; escrita (POST/PUT/DELETE) é o CRUD de admin,
 * fechado por login com JWT e papel ADMIN na configuração de segurança —
 * aqui no controller não há nenhuma checagem manual, igual ao desenho que
 * o Spring Security propõe (regra central, rota limpa).
 */
@Tag(name = "Produtos", description = "Catálogo público e CRUD de admin")
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService service;

    /** Dependência injetada pelo construtor, igual ao serviço. */
    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    /**
     * GET /produtos — lista o catálogo da vitrine.
     *
     * <p>O {@code stream().map(...).toList()} é o {@code produtos.map(p => ...)}
     * do JavaScript com outra roupa: transforma cada entidade no DTO público
     * sem alterar a lista original.
     */
    @Operation(summary = "Lista o catálogo (público)")
    @GetMapping
    public List<ProdutoResposta> listar() {
        return service.listar().stream()
                .map(ProdutoResposta::de)
                .toList();
    }

    /**
     * GET /produtos/{id} — detalha um produto.
     *
     * <p>{@code @PathVariable} pega o trecho da URL e já converte pra
     * {@code Long}; se vier texto no lugar do número, o Spring responde 400
     * sozinho. Id que não existe vira {@link ProdutoNaoEncontradoException} no
     * serviço e o tratador de erros traduz pra 404.
     */
    @Operation(summary = "Detalha um produto (público)")
    @GetMapping("/{id}")
    public ProdutoResposta detalhar(@PathVariable Long id) {
        return ProdutoResposta.de(service.detalhar(id));
    }

    /**
     * POST /produtos — admin cria um produto.
     *
     * <p>{@code @RequestBody} converte o JSON no DTO de entrada e
     * {@code @Valid} dispara a validação das anotações dele: dado inválido
     * nem chega neste método, o tratador de erros responde 400 com os campos.
     * Criação bem-sucedida é 201 Created com o cabeçalho {@code Location}
     * apontando pra URL do produto novo — o {@code ResponseEntity} é quem
     * deixa controlar status e cabeçalho, em vez de devolver só o corpo.
     */
    @Operation(summary = "Cria produto (admin)")
    @PostMapping
    public ResponseEntity<ProdutoResposta> criar(@Valid @RequestBody ProdutoRequisicao dados) {
        Produto criado = service.criar(dados);
        URI endereco = URI.create("/produtos/" + criado.getId());
        return ResponseEntity.created(endereco).body(ProdutoResposta.de(criado));
    }

    /**
     * PUT /produtos/{id} — admin edita um produto (substituição inteira).
     * Id inexistente vira 404 no serviço; slug de outro produto, 409.
     */
    @Operation(summary = "Edita produto (admin)")
    @PutMapping("/{id}")
    public ProdutoResposta atualizar(@PathVariable Long id,
            @Valid @RequestBody ProdutoRequisicao dados) {
        return ProdutoResposta.de(service.atualizar(id, dados));
    }

    /**
     * DELETE /produtos/{id} — admin exclui um produto.
     * Sucesso é 204 No Content: deu certo e não há corpo pra devolver.
     */
    @Operation(summary = "Exclui produto (admin)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
