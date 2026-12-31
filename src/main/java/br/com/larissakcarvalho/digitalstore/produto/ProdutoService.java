package br.com.larissakcarvalho.digitalstore.produto;

import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Serviço de produtos: onde mora a regra de negócio, entre a rota e o dado.
 *
 * <p>Hoje ele só repassa o repositório, e mesmo assim a camada já nasce
 * separada: controller cuida de HTTP (status, JSON), serviço cuida de regra
 * (o que pode, o que não pode) e repositório cuida de onde o dado vem. É a
 * mesma divisão rota → controller → model da API em Node, com nomes do Spring.
 * Quando o CRUD de admin entrar, validações como "slug não pode repetir"
 * moram aqui, não no controller.
 */
@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    /**
     * Injeção de dependência pelo construtor: o Spring percebe o parâmetro,
     * encontra o {@code @Repository} correspondente e entrega pronto. Não
     * precisa de {@code @Autowired} quando há um único construtor. Nos testes,
     * dá pra passar um repositório falso na mão — é o que torna a classe
     * testável sem subir o Spring inteiro.
     */
    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    /** Lista o catálogo completo da vitrine. */
    public List<Produto> listar() {
        return repository.listarTodos();
    }

    /**
     * Detalha um produto ou lança {@link ProdutoNaoEncontradoException}.
     * O {@code orElseThrow} do Optional transforma "não achei" em exceção de
     * domínio; quem traduz isso pra HTTP 404 é o tratador de erros, não aqui.
     */
    public Produto detalhar(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }
}
