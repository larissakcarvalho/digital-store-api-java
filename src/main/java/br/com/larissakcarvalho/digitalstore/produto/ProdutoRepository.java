package br.com.larissakcarvalho.digitalstore.produto;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de produtos: a camada que sabe de onde os dados vêm — agora, do
 * MySQL, via Spring Data JPA.
 *
 * <p>Repara no que sumiu: na etapa anterior esta era uma classe com a lista
 * semeada na mão. Agora é só uma <em>interface</em> estendendo
 * {@link JpaRepository} e o Spring Data gera a implementação em tempo de
 * execução: {@code findAll}, {@code findById}, {@code save}, {@code count},
 * {@code deleteById} e mais um punhado vêm prontos, sem uma linha de SQL.
 * É o equivalente aos métodos que o model do Sequelize já trazia
 * ({@code Product.findAll()}, {@code Product.findByPk(id)}).
 *
 * <p>E o método abaixo nem existe no JpaRepository: o Spring Data lê o
 * <em>nome</em> do método e monta a consulta — {@code findAllByOrderByIdAsc}
 * vira "busque todos ordenando por id crescente". Nome de método como
 * linguagem de consulta é a parte mais estranha (e mais produtiva) do Spring
 * Data; quando o nome não basta, entra {@code @Query} com JPQL/SQL explícito.
 *
 * <p>Serviço e controller não mudaram de forma: continuam pedindo
 * {@code ProdutoRepository} no construtor. Trocar memória por banco sem
 * tocar em quem consome é exatamente pra isso que a camada existe.
 */
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /** Catálogo completo na ordem de cadastro (id crescente), como na vitrine. */
    List<Produto> findAllByOrderByIdAsc();

    /**
     * Slug já está em uso? Consulta derivada do nome de novo:
     * {@code existsBySlug} vira um SELECT de existência — o serviço usa pra
     * barrar duplicado com erro claro antes de bater na constraint do banco.
     */
    boolean existsBySlug(String slug);

    /**
     * Slug em uso por OUTRO produto? Na edição, manter o próprio slug é
     * legítimo; o que não pode é tomar o slug do vizinho. O {@code AndIdNot}
     * exclui o próprio registro da conferência.
     */
    boolean existsBySlugAndIdNot(String slug, Long id);
}
