package br.com.larissakcarvalho.digitalstore.seguranca;

import br.com.larissakcarvalho.digitalstore.usuario.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Emite e confere o JWT — o mesmo papel do {@code jsonwebtoken} na API em
 * Node: token assinado com um segredo, carregando quem é a pessoa (subject =
 * e-mail) e o papel dela, com prazo de validade.
 *
 * <p>O segredo vem de variável de ambiente ({@code JWT_SECRET}), nunca do
 * código. Sem segredo configurado a aplicação nem sobe — falhar alto na
 * subida é melhor que assinar token com segredo conhecido de todo mundo.
 * HS256 exige pelo menos 32 caracteres (256 bits) de segredo.
 *
 * <p>Token válido prova "foi esta API que emitiu e não venceu"; quem confere
 * a assinatura a cada requisição é o {@link FiltroDeAutenticacao}.
 */
@Service
public class ServicoDeToken {

    private final SecretKey chave;
    private final long validadeMillis;

    public ServicoDeToken(
            @Value("${app.jwt.segredo}") String segredo,
            @Value("${app.jwt.validade-horas:24}") long validadeHoras) {
        if (segredo == null || segredo.length() < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET precisa ter pelo menos 32 caracteres (defina a variável de ambiente)");
        }
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        // Teto de validade: valor absurdo na variável viraria token quase
        // eterno (e o cálculo em milissegundos transbordaria). 1h a 7 dias,
        // igual ao teto da API em Node; fora disso a aplicação não sobe.
        if (validadeHoras < 1 || validadeHoras > 7 * 24) {
            throw new IllegalStateException(
                    "JWT_VALIDADE_HORAS precisa ficar entre 1 e 168 (7 dias)");
        }
        this.validadeMillis = validadeHoras * 60 * 60 * 1000;
    }

    /** Assina um token novo pra pessoa que acabou de entrar. */
    public String gerarToken(Usuario usuario) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("nome", usuario.getNome())
                .claim("papel", usuario.getPapel().name())
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + validadeMillis))
                .signWith(chave)
                .compact();
    }

    /**
     * Confere assinatura e validade e devolve o e-mail (subject) do token.
     * Token adulterado ou vencido lança exceção da biblioteca — quem chama
     * (o filtro) trata como "sem login", sem vazar detalhe pro cliente.
     */
    public String extrairEmail(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }
}
