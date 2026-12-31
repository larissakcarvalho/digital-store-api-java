package br.com.larissakcarvalho.digitalstore.produto;

/**
 * Exceção de domínio pra regra de negócio que a validação de campo não pega.
 *
 * <p>O {@code @Valid} confere campo a campo (nome presente, preço positivo).
 * Regra que cruza campos — preço com desconto menor que o preço cheio — é
 * decisão do serviço, e quando ela falha o cliente recebe 400 com a mensagem
 * daqui, no mesmo formato padronizado dos outros erros.
 */
public class DadosInvalidosException extends RuntimeException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
