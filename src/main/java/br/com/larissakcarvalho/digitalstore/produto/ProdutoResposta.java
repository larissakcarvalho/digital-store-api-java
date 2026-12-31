package br.com.larissakcarvalho.digitalstore.produto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO de saída: o formato exato que a API devolve em JSON.
 *
 * <p>Separar DTO de entidade é o que impede o banco de vazar pra fora: se
 * amanhã {@link Produto} ganhar um campo interno (custo, fornecedor), ele não
 * aparece na vitrine por acidente. No Node isso costuma ser um objeto montado
 * na mão no controller; aqui é um tipo com nome, e o Jackson (a biblioteca de
 * JSON do Spring) converte record → JSON sozinho, campo a campo.
 *
 * <p>Record continua perfeito aqui: DTO nasce completo, é imutável e só
 * transporta dado. Quem não podia ser record era a entidade, que o JPA
 * precisa montar aos poucos ao ler do banco.
 */
public record ProdutoResposta(
        Long id,
        String nome,
        String slug,
        String descricao,
        BigDecimal preco,
        BigDecimal precoComDesconto,
        boolean emPromocao,
        int estoque,
        String imagem,
        List<String> tamanhos) {

    /** Converte a entidade pro formato público da API. */
    public static ProdutoResposta de(Produto produto) {
        return new ProdutoResposta(
                produto.getId(),
                produto.getNome(),
                produto.getSlug(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getPrecoComDesconto(),
                produto.emPromocao(),
                produto.getEstoque(),
                produto.getImagem(),
                produto.getTamanhos());
    }
}
