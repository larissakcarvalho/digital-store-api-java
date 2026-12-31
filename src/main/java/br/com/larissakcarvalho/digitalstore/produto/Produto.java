package br.com.larissakcarvalho.digitalstore.produto;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade Produto: o item do catálogo da Digital Store, agora persistido.
 *
 * <p>Na etapa anterior era um {@code record} imutável em memória. Com o JPA,
 * vira uma classe comum anotada com {@code @Entity}: é o equivalente ao
 * {@code Product.init(...)} do Sequelize na API em Node — cada instância é uma
 * linha da tabela {@code produtos} e cada campo, uma coluna. O Hibernate (a
 * implementação do JPA que o Spring Boot traz) gera o SQL por baixo.
 *
 * <p>Por que não continua record? O JPA precisa criar o objeto vazio e ir
 * preenchendo os campos ao ler do banco, então exige construtor sem argumentos
 * e campos mutáveis. Record é imutável e só nasce completo — ótimo pra DTO
 * (continua sendo usado no {@link ProdutoResposta}), incompatível com entidade.
 *
 * <p>Dinheiro é {@link BigDecimal}, nunca {@code double}: ponto flutuante
 * arredonda centavo errado (0.1 + 0.2 != 0.3), e o DECIMAL do MySQL existe
 * pelo mesmo motivo. {@code precoComDesconto} zero significa "sem promoção",
 * igual à API em Node.
 */
@Entity
@Table(name = "produtos")
public class Produto {

    /** Chave primária gerada pelo banco (AUTO_INCREMENT no MySQL). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    /** Identificador legível pra URL (ex.: tenis-runner-pro); único no catálogo. */
    @Column(nullable = false, unique = true)
    private String slug;

    /** Texto curto de apresentação; 500 caracteres bastam pra vitrine. */
    @Column(length = 500)
    private String descricao;

    /** DECIMAL(10,2): até 8 dígitos inteiros e 2 casas — preço, sem surpresa. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "preco_com_desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoComDesconto = BigDecimal.ZERO;

    @Column(nullable = false)
    private int estoque;

    /** Caminho ou URL da imagem principal; URL longa cabe nos 500. */
    @Column(length = 500)
    private String imagem;

    /**
     * Grade de tamanhos (38–43, P–GG...). Lista de textos simples não cabe numa
     * coluna só, então o JPA cria uma tabelinha {@code produto_tamanhos} ligada
     * por chave estrangeira — é o {@code @ElementCollection}. O
     * {@code @OrderColumn} guarda a ordem da grade (P antes de M antes de G),
     * que sem isso o banco não garante. EAGER porque a vitrine sempre mostra a
     * grade junto do produto; buscar depois, um a um, seria o famoso N+1.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "produto_tamanhos", joinColumns = @JoinColumn(name = "produto_id"))
    @Column(name = "tamanho", nullable = false)
    @OrderColumn(name = "ordem")
    private List<String> tamanhos = new ArrayList<>();

    /** Construtor vazio exigido pelo JPA pra materializar linhas do banco. */
    protected Produto() {
    }

    /** Construtor de uso normal: produto novo ainda sem id (o banco gera). */
    public Produto(String nome, String slug, String descricao, BigDecimal preco,
            BigDecimal precoComDesconto, int estoque, String imagem, List<String> tamanhos) {
        this.nome = nome;
        this.slug = slug;
        this.descricao = descricao;
        this.preco = preco;
        this.precoComDesconto = precoComDesconto == null ? BigDecimal.ZERO : precoComDesconto;
        this.estoque = estoque;
        this.imagem = imagem;
        this.tamanhos = tamanhos == null ? new ArrayList<>() : new ArrayList<>(tamanhos);
    }

    /** Verdadeiro quando há promoção ativa (preço com desconto maior que zero). */
    public boolean emPromocao() {
        return precoComDesconto != null && precoComDesconto.signum() > 0;
    }

    // Getters no padrão JavaBean (getNome, getPreco...): é o que o JPA e o
    // Jackson esperam de uma entidade. Sem setters por enquanto — quem altera
    // produto é o CRUD de admin da próxima etapa, com regra no serviço.

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSlug() {
        return slug;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public BigDecimal getPrecoComDesconto() {
        return precoComDesconto;
    }

    public int getEstoque() {
        return estoque;
    }

    public String getImagem() {
        return imagem;
    }

    /** Cópia da grade: quem recebe não altera a lista interna da entidade. */
    public List<String> getTamanhos() {
        return List.copyOf(tamanhos);
    }
}
