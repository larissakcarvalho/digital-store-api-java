package br.com.larissakcarvalho.digitalstore.config;

import br.com.larissakcarvalho.digitalstore.produto.Produto;
import br.com.larissakcarvalho.digitalstore.produto.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Semeia o catálogo com os 8 produtos de exemplo na primeira subida.
 *
 * <p>É o {@code seed} da API em Node, com uma diferença de comportamento: lá o
 * seed roda quando alguém chama o script; aqui o {@link CommandLineRunner}
 * roda sozinho toda vez que a aplicação sobe — mas só grava se a tabela
 * estiver vazia. Banco já populado (inclusive com produtos editados pelo
 * admin) nunca é sobrescrito. Sem essa guarda, cada restart duplicaria o
 * catálogo ou desfaria edição alheia.
 *
 * <p>Os produtos são os mesmos da Digital Store atual: mesmos nomes, preços,
 * estoque, imagens e grades. Preços com {@code new BigDecimal("...")} a partir
 * de String, nunca de double, pra não herdar erro de arredondamento. Os ids
 * não são informados: quem gera é o banco, na ordem da lista.
 */
@Component
public class SemeadorDeProdutos implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SemeadorDeProdutos.class);

    private final ProdutoRepository repository;

    public SemeadorDeProdutos(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("Catálogo já tem produtos; seed inicial ignorado.");
            return;
        }
        repository.saveAll(catalogoDeExemplo());
        log.info("Catálogo semeado com {} produtos de exemplo.", repository.count());
    }

    /** Os 8 produtos demonstrativos, espelhando o seed da loja em Node. */
    private List<Produto> catalogoDeExemplo() {
        return List.of(
                new Produto("Tênis Urban Classic", "tenis-urban-classic",
                        "O clássico que acompanha qualquer caminho.",
                        new BigDecimal("399.90"), new BigDecimal("299.90"), 20,
                        "https://frontend-projeto-scne.vercel.app/produc-image-4.jpeg", List.of("38", "39", "40", "41", "42", "43")),
                new Produto("Tênis Runner Pro", "tenis-runner-pro",
                        "Leveza e resposta a cada passo.",
                        new BigDecimal("529.90"), new BigDecimal("449.90"), 18,
                        "https://frontend-projeto-scne.vercel.app/home-slide-8.jpeg", List.of("37", "38", "39", "40", "41", "42")),
                new Produto("Tênis Street Low", "tenis-street-low",
                        "Design urbano para qualquer ocasião.",
                        new BigDecimal("329.90"), BigDecimal.ZERO, 12,
                        "https://frontend-projeto-scne.vercel.app/produc-image-2.jpeg", List.of("38", "39", "40", "41", "42", "43")),
                new Produto("Tênis Air Motion", "tenis-air-motion",
                        "Amortecimento macio para ir mais longe.",
                        new BigDecimal("449.90"), new BigDecimal("379.90"), 15,
                        "https://frontend-projeto-scne.vercel.app/produc-image-5.jpeg", List.of("37", "38", "39", "40", "41", "42")),
                new Produto("Camiseta Essential", "camiseta-essential",
                        "Toque macio e caimento confortável.",
                        new BigDecimal("119.90"), new BigDecimal("89.90"), 30,
                        "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=85",
                        List.of("P", "M", "G", "GG")),
                new Produto("Moletom Comfort", "moletom-comfort",
                        "Aconchegante por dentro e cheio de estilo.",
                        new BigDecimal("219.90"), BigDecimal.ZERO, 16,
                        "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=900&q=85",
                        List.of("P", "M", "G", "GG")),
                new Produto("Mochila Everyday", "mochila-everyday",
                        "Espaço para a sua rotina com visual minimalista.",
                        new BigDecimal("239.90"), new BigDecimal("189.90"), 10,
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=85",
                        List.of()),
                new Produto("Tênis Court Retro", "tenis-court-retro",
                        "Silhueta retrô com conforto de hoje.",
                        new BigDecimal("349.90"), BigDecimal.ZERO, 14,
                        "https://frontend-projeto-scne.vercel.app/produc-image-1.jpeg", List.of("38", "39", "40", "41", "42", "43")));
    }
}
