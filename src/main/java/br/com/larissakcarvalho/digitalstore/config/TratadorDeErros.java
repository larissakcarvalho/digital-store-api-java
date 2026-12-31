package br.com.larissakcarvalho.digitalstore.config;

import br.com.larissakcarvalho.digitalstore.produto.ProdutoNaoEncontradoException;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Tratador global de erros — o equivalente ao middleware errorHandler do
 * Express, só que declarado por anotação em vez de registrado na mão.
 *
 * <p>{@code @RestControllerAdvice} faz o Spring chamar estes métodos quando
 * qualquer controller lança a exceção indicada. Assim o controller e o serviço
 * falam a língua do domínio ("produto não encontrado") e só aqui isso vira
 * HTTP (404 + corpo padronizado). Quem consome a API recebe sempre o mesmo
 * formato de erro, nunca a página de erro padrão do servidor.
 */
@RestControllerAdvice
public class TratadorDeErros {

    /** Formato único de erro da API: status, mensagem e quando aconteceu. */
    public record ErroResposta(int status, String mensagem, LocalDateTime momento) {
    }

    /** Produto inexistente é 404, com a mensagem da exceção de domínio. */
    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarProdutoNaoEncontrado(
            ProdutoNaoEncontradoException excecao) {
        ErroResposta corpo = new ErroResposta(
                HttpStatus.NOT_FOUND.value(), excecao.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(corpo);
    }
}
