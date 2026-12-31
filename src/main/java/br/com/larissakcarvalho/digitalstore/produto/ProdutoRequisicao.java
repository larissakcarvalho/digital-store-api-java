package br.com.larissakcarvalho.digitalstore.produto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO de entrada do CRUD de admin: o formato que a API aceita pra criar e
 * editar produto (POST/PUT /produtos).
 *
 * <p>Separar entrada de saída é o que impede o cliente de mandar o que não
 * deve: aqui não existe {@code id} nem {@code emPromocao} — id quem gera é o
 * banco e promoção é derivada do preço com desconto. Se o JSON trouxer esses
 * campos, eles são simplesmente ignorados. Na API em Node isso era o
 * {@code req.body} filtrado na mão no controller; aqui o filtro é o tipo.
 *
 * <p>As anotações são a validação declarativa do Bean Validation: com
 * {@code @Valid} no controller, o Spring confere cada regra antes de chamar o
 * método e devolve 400 com os campos errados se algo falhar — o papel que um
 * schema do Zod/Joi faz no Node, só que colado no campo. Regra que envolve
 * dois campos (desconto menor que o preço) não cabe numa anotação só: mora no
 * serviço.
 *
 * <p>Record de novo: DTO nasce completo do JSON e não muda depois. Tipos
 * "caixa" ({@code Integer}, não {@code int}) nos números obrigatórios pra
 * distinguir "não mandou" (null, cai no @NotNull) de "mandou zero".
 */
public record ProdutoRequisicao(

        @NotBlank(message = "nome é obrigatório")
        @Size(max = 120, message = "nome deve ter no máximo 120 caracteres")
        String nome,

        /** Slug é identificador de URL: minúsculas, números e hífen, sem começar/terminar com hífen. */
        @NotBlank(message = "slug é obrigatório")
        @Size(max = 120, message = "slug deve ter no máximo 120 caracteres")
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
                message = "slug deve ter só letras minúsculas, números e hífens")
        String slug,

        @Size(max = 500, message = "descricao deve ter no máximo 500 caracteres")
        String descricao,

        @NotNull(message = "preco é obrigatório")
        @Positive(message = "preco deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "preco deve ter no máximo 2 casas decimais")
        BigDecimal preco,

        /** Zero ou ausente = sem promoção, igual à API em Node. */
        @DecimalMin(value = "0", message = "precoComDesconto não pode ser negativo")
        @Digits(integer = 8, fraction = 2,
                message = "precoComDesconto deve ter no máximo 2 casas decimais")
        BigDecimal precoComDesconto,

        @NotNull(message = "estoque é obrigatório")
        @Min(value = 0, message = "estoque não pode ser negativo")
        @Max(value = 1_000_000, message = "estoque deve ser no máximo 1000000")
        Integer estoque,

        // Imagem é URL https ou caminho local de imagem — nada de http,
        // esquema estranho (javascript:, data:) ou credencial embutida.
        @Size(max = 500, message = "imagem deve ter no máximo 500 caracteres")
        @Pattern(regexp = "^(https://[^\\s@]+|/[A-Za-z0-9._/-]+\\.(jpeg|jpg|png|webp|svg))$",
                message = "imagem deve ser URL https ou caminho local de imagem")
        String imagem,

        /** Grade de tamanhos; pode vir vazia (mochila não tem tamanho), cada item não. */
        @Size(max = 20, message = "tamanhos deve ter no máximo 20 itens")
        List<@NotBlank(message = "tamanho não pode ser vazio")
             @Size(max = 10, message = "tamanho deve ter no máximo 10 caracteres") String> tamanhos) {

    /** Desconto normalizado: ausente vira zero ("sem promoção") num lugar só. */
    public BigDecimal precoComDescontoOuZero() {
        return precoComDesconto == null ? BigDecimal.ZERO : precoComDesconto;
    }

    /** Grade normalizada: ausente vira lista vazia, nunca null pra dentro da entidade. */
    public List<String> tamanhosOuVazio() {
        return tamanhos == null ? List.of() : tamanhos;
    }
}
