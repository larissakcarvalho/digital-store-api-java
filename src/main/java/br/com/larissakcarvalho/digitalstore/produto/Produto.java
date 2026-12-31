package br.com.larissakcarvalho.digitalstore.produto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Entidade Produto: o item do catálogo da Digital Store.
 *
 * <p>É um {@code record} — a forma curta do Java pra uma classe só de dados,
 * imutável. No TypeScript seria uma {@code interface} + objeto literal; aqui
 * o compilador gera construtor, getters ({@code nome()}, {@code preco()}...),
 * {@code equals}, {@code hashCode} e {@code toString} a partir desta lista de
 * campos. Não existe "objeto solto" em Java: todo dado nasce de um tipo.
 *
 * <p>Os campos espelham o model Product da API em Node (Sequelize):
 * {@code price} vira {@code preco} e {@code price_with_discount} vira
 * {@code precoComDesconto}, onde zero significa "sem promoção", igual lá.
 *
 * <p>Dinheiro é {@link BigDecimal}, nunca {@code double}: ponto flutuante
 * arredonda centavo errado (0.1 + 0.2 != 0.3), e o DECIMAL do MySQL existe
 * pelo mesmo motivo. Quando a persistência entrar (Spring Data JPA), esta
 * classe ganha {@code @Entity} e vira a tabela {@code products}.
 *
 * @param id               identificador único do produto
 * @param nome             nome exibido na vitrine
 * @param slug             identificador legível pra URL (ex.: tenis-runner-pro)
 * @param descricao        texto curto de apresentação
 * @param preco            preço cheio, em reais
 * @param precoComDesconto preço promocional; zero = sem promoção
 * @param estoque          quantidade disponível
 * @param imagem           caminho ou URL da imagem principal
 * @param tamanhos         grade de tamanhos (vazia quando não se aplica)
 */
public record Produto(
        Long id,
        String nome,
        String slug,
        String descricao,
        BigDecimal preco,
        BigDecimal precoComDesconto,
        int estoque,
        String imagem,
        List<String> tamanhos) {

    /**
     * Construtor compacto do record: roda antes de atribuir os campos e serve
     * pra validar/normalizar. Aqui garante que a lista de tamanhos nunca seja
     * nula nem mutável por fora — quem recebe um Produto não consegue alterar
     * a grade dele. É o encapsulamento que no JS a gente simula com convenção.
     */
    public Produto {
        tamanhos = tamanhos == null ? List.of() : List.copyOf(tamanhos);
    }

    /** Verdadeiro quando há promoção ativa (preço com desconto maior que zero). */
    public boolean emPromocao() {
        return precoComDesconto != null && precoComDesconto.signum() > 0;
    }
}
