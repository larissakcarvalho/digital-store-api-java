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
 * <p>{@code @Transactional(readOnly = true)} na classe: leitura dentro de
 * transação é o padrão saudável no JPA — garante uma sessão consistente do
 * começo ao fim da operação e avisa o Hibernate que nada vai ser alterado
 * (ele pula a verificação de mudanças). Os métodos de escrita sobrescrevem
 * com {@code @Transactional} comum. No Sequelize a transação era manual e
 * rara; aqui ela vira anotação e hábito.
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

    /**
     * Cria um produto novo a partir do DTO já validado campo a campo.
     *
     * <p>Aqui entram as regras que o {@code @Valid} não alcança: slug único no
     * catálogo e desconto menor que o preço. Conferir o slug antes de gravar
     * transforma o que seria erro de constraint do banco (500 feio) em 409
     * claro; a constraint continua no banco como última defesa.
     */
    @Transactional
    public Produto criar(ProdutoRequisicao dados) {
        validarRegras(dados);
        if (repository.existsBySlug(dados.slug())) {
            throw new SlugDuplicadoException(dados.slug());
        }
        Produto produto = new Produto(
                dados.nome(), dados.slug(), dados.descricao(), dados.preco(),
                dados.precoComDescontoOuZero(), dados.estoque(), dados.imagem(),
                dados.tamanhosOuVazio());
        return repository.save(produto);
    }

    /**
     * Edita um produto existente (PUT: substitui os dados inteiros, igual ao
     * formulário de admin da loja atual — não é PATCH parcial).
     *
     * <p>Manter o próprio slug é permitido; tomar o de outro produto, não —
     * é o {@code existsBySlugAndIdNot}. E repara que não há {@code save}:
     * a entidade foi carregada dentro da transação, então o Hibernate detecta
     * as mudanças e grava sozinho no commit (dirty checking).
     */
    @Transactional
    public Produto atualizar(Long id, ProdutoRequisicao dados) {
        Produto produto = detalhar(id);
        validarRegras(dados);
        if (repository.existsBySlugAndIdNot(dados.slug(), id)) {
            throw new SlugDuplicadoException(dados.slug());
        }
        produto.atualizar(
                dados.nome(), dados.slug(), dados.descricao(), dados.preco(),
                dados.precoComDescontoOuZero(), dados.estoque(), dados.imagem(),
                dados.tamanhosOuVazio());
        return produto;
    }

    /**
     * Exclui um produto. Id inexistente é 404, não silêncio: quem chamou
     * DELETE achando que apagou algo merece saber que não havia nada lá.
     * A grade de tamanhos sai junto (é coleção da própria entidade).
     */
    @Transactional
    public void excluir(Long id) {
        Produto produto = detalhar(id);
        repository.delete(produto);
    }

    /** Regra cruzada: promoção de verdade é desconto positivo E menor que o preço. */
    private void validarRegras(ProdutoRequisicao dados) {
        if (dados.precoComDescontoOuZero().compareTo(dados.preco()) >= 0
                && dados.precoComDescontoOuZero().signum() > 0) {
            throw new DadosInvalidosException(
                    "precoComDesconto deve ser menor que preco");
        }
    }
}
