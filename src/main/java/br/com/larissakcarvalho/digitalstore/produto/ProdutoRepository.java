package br.com.larissakcarvalho.digitalstore.produto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Repositório de produtos: a camada que sabe de onde os dados vêm.
 *
 * <p>Nesta primeira etapa os dados vivem em memória, semeados com os mesmos
 * 8 produtos de exemplo da Digital Store atual (o seed do catálogo
 * demonstrativo da API em Node). É de propósito: primeiro a API responde,
 * depois o banco entra. Quando o Spring Data JPA chegar, esta classe vira uma
 * interface {@code extends JpaRepository<Produto, Long>} e o resto do código
 * (serviço e controller) não muda — é pra isso que a camada existe.
 *
 * <p>A anotação {@code @Repository} registra a classe no contêiner do Spring,
 * que cria uma única instância e a injeta onde for pedida no construtor. É a
 * injeção de dependência: em vez de {@code new ProdutoRepository()} espalhado
 * pelo código (ou um require de singleton, como no Node), quem precisa declara
 * a dependência e o Spring entrega.
 */
@Repository
public class ProdutoRepository {

    /**
     * Catálogo semeado. {@code List.of} cria lista imutável: ninguém altera o
     * catálogo por acidente nesta etapa. Preços com {@code new BigDecimal("...")}
     * a partir de String, nunca de double, pra não herdar erro de arredondamento.
     */
    private final List<Produto> produtos = List.of(
            new Produto(1L, "Tênis Urban Classic", "tenis-urban-classic",
                    "O clássico que acompanha qualquer caminho.",
                    new BigDecimal("399.90"), new BigDecimal("299.90"), 20,
                    "/produc-image-4.jpeg", List.of("38", "39", "40", "41", "42", "43")),
            new Produto(2L, "Tênis Runner Pro", "tenis-runner-pro",
                    "Leveza e resposta a cada passo.",
                    new BigDecimal("529.90"), new BigDecimal("449.90"), 18,
                    "/home-slide-8.jpeg", List.of("37", "38", "39", "40", "41", "42")),
            new Produto(3L, "Tênis Street Low", "tenis-street-low",
                    "Design urbano para qualquer ocasião.",
                    new BigDecimal("329.90"), BigDecimal.ZERO, 12,
                    "/produc-image-2.jpeg", List.of("38", "39", "40", "41", "42", "43")),
            new Produto(4L, "Tênis Air Motion", "tenis-air-motion",
                    "Amortecimento macio para ir mais longe.",
                    new BigDecimal("449.90"), new BigDecimal("379.90"), 15,
                    "/produc-image-5.jpeg", List.of("37", "38", "39", "40", "41", "42")),
            new Produto(5L, "Camiseta Essential", "camiseta-essential",
                    "Toque macio e caimento confortável.",
                    new BigDecimal("119.90"), new BigDecimal("89.90"), 30,
                    "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=85",
                    List.of("P", "M", "G", "GG")),
            new Produto(6L, "Moletom Comfort", "moletom-comfort",
                    "Aconchegante por dentro e cheio de estilo.",
                    new BigDecimal("219.90"), BigDecimal.ZERO, 16,
                    "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=900&q=85",
                    List.of("P", "M", "G", "GG")),
            new Produto(7L, "Mochila Everyday", "mochila-everyday",
                    "Espaço para a sua rotina com visual minimalista.",
                    new BigDecimal("239.90"), new BigDecimal("189.90"), 10,
                    "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=85",
                    List.of()),
            new Produto(8L, "Tênis Court Retro", "tenis-court-retro",
                    "Silhueta retrô com conforto de hoje.",
                    new BigDecimal("349.90"), BigDecimal.ZERO, 14,
                    "/produc-image-1.jpeg", List.of("38", "39", "40", "41", "42", "43")));

    /** Todos os produtos do catálogo, na ordem semeada. */
    public List<Produto> listarTodos() {
        return produtos;
    }

    /**
     * Busca por id devolvendo {@link Optional}: o tipo deixa explícito que
     * pode não existir, e quem chama é obrigado a tratar a ausência. É a defesa
     * do Java contra o {@code NullPointerException} — o equivalente honesto do
     * {@code Produto | undefined} do TypeScript, cobrado pelo compilador.
     */
    public Optional<Produto> buscarPorId(Long id) {
        return produtos.stream()
                .filter(produto -> produto.id().equals(id))
                .findFirst();
    }
}
