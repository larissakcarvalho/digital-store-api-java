package br.com.larissakcarvalho.digitalstore.config;

import br.com.larissakcarvalho.digitalstore.produto.DadosInvalidosException;
import br.com.larissakcarvalho.digitalstore.produto.ProdutoNaoEncontradoException;
import br.com.larissakcarvalho.digitalstore.produto.SlugDuplicadoException;
import br.com.larissakcarvalho.digitalstore.usuario.EmailDuplicadoException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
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

    /**
     * Formato do erro de validação: o mesmo envelope, mais o mapa
     * campo → problema, pra quem consome apontar o erro no formulário.
     */
    public record ErroValidacaoResposta(int status, String mensagem,
            Map<String, String> campos, LocalDateTime momento) {
    }

    /** Produto inexistente é 404, com a mensagem da exceção de domínio. */
    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarProdutoNaoEncontrado(
            ProdutoNaoEncontradoException excecao) {
        ErroResposta corpo = new ErroResposta(
                HttpStatus.NOT_FOUND.value(), excecao.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(corpo);
    }

    /** Slug repetido é conflito com o estado atual do catálogo: 409. */
    @ExceptionHandler(SlugDuplicadoException.class)
    public ResponseEntity<ErroResposta> tratarSlugDuplicado(SlugDuplicadoException excecao) {
        ErroResposta corpo = new ErroResposta(
                HttpStatus.CONFLICT.value(), excecao.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    /**
     * Última linha de defesa do slug único: se duas criações simultâneas
     * passarem pela conferência do serviço, quem barra é a constraint do
     * banco — e isso também é 409 pro cliente, não 500.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResposta> tratarIntegridade(
            DataIntegrityViolationException excecao) {
        ErroResposta corpo = new ErroResposta(
                HttpStatus.CONFLICT.value(),
                "Os dados conflitam com um registro existente (slug único).",
                LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    /** E-mail já cadastrado é conflito, igual ao slug repetido: 409. */
    @ExceptionHandler(EmailDuplicadoException.class)
    public ResponseEntity<ErroResposta> tratarEmailDuplicado(
            EmailDuplicadoException excecao) {
        ErroResposta corpo = new ErroResposta(
                HttpStatus.CONFLICT.value(), excecao.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    /**
     * Login recusado é 401, com a mensagem genérica do serviço — nunca
     * revela se o problema foi o e-mail ou a senha.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroResposta> tratarCredenciaisInvalidas(
            BadCredentialsException excecao) {
        ErroResposta corpo = new ErroResposta(
                HttpStatus.UNAUTHORIZED.value(), excecao.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(corpo);
    }

    /** Regra de negócio cruzada (desconto >= preço) é dado inválido: 400. */
    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ErroResposta> tratarDadosInvalidos(DadosInvalidosException excecao) {
        ErroResposta corpo = new ErroResposta(
                HttpStatus.BAD_REQUEST.value(), excecao.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    /**
     * Falha do {@code @Valid}: 400 com cada campo errado e o porquê. O Spring
     * entrega todos os erros de uma vez (não para no primeiro), então o
     * formulário corrige tudo numa viagem só. LinkedHashMap mantém a ordem
     * em que os erros foram encontrados.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroValidacaoResposta> tratarValidacao(
            MethodArgumentNotValidException excecao) {
        Map<String, String> campos = new LinkedHashMap<>();
        excecao.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        ErroValidacaoResposta corpo = new ErroValidacaoResposta(
                HttpStatus.BAD_REQUEST.value(), "Dados inválidos", campos, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }
}
