package br.com.larissakcarvalho.digitalstore.produto;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de produtos: onde mora a regra de negócio, entre a rota e o dado.
 *
 * <p>Controller cuida de HTTP (status, JSON), serviço cuida de regra (o que
 * pode, o que não pode) e repositório cuida de onde o dado vem. É a mesma
 * divisão rota → controller → model da API em Node, com nomes do Spring.
 * Quando o CRUD de admin entrar, validações como "slug não pode repetir"
 * moram aqui, não no controller.
 *
 * <p>{@code @Transactional(readOnly = true)}: leitura dentro de transação é o
 * padrão saudável no JPA — garante uma sessão consistente do começo ao fim da
 * operação e avisa o Hibernate que nada vai ser alterado (ele pula a
 * verificação de mudanças). No Sequelize a transação era manual e rara; aqui
 * ela vira anotação e hábito.
 */
@Service
@Transactional(readOnly = true)
public class ProdutoService {

    private final ProdutoRepository repository;

    /**
     * Injeção de dependência pelo construtor: o Spring percebe o parâmetro,
     * encontra o repositório correspondente e entrega pronto. Não precisa de
     * {@code @Autowired} quando há um único construtor.
     */
    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    /** Lista o catálogo completo da vitrine, na ordem de cadastro. */
    public List<Produto> listar() {
        return repository.findAllByOrderByIdAsc();
    }

    /**
     * Detalha um produto ou lança {@link ProdutoNaoEncontradoException}.
     * O {@code findById} do Spring Data devolve {@code Optional} — o tipo deixa
     * explícito que pode não existir, e o {@code orElseThrow} transforma
     * "não achei" em exceção de domínio. Quem traduz isso pra HTTP 404 é o
     * tratador de erros, não aqui.
     */
    public Produto detalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }
}
