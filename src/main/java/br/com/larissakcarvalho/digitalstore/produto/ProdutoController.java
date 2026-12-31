package br.com.larissakcarvalho.digitalstore.produto;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
 */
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
    @GetMapping("/{id}")
    public ProdutoResposta detalhar(@PathVariable Long id) {
        return ProdutoResposta.de(service.detalhar(id));
    }
}
