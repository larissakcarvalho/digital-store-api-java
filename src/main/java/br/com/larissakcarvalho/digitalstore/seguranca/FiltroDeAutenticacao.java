package br.com.larissakcarvalho.digitalstore.seguranca;

import br.com.larissakcarvalho.digitalstore.usuario.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro que roda uma vez por requisição e traduz o cabeçalho
 * {@code Authorization: Bearer <token>} em "pessoa logada" pro Spring
 * Security. É o middleware {@code auth} da API em Node, com outra roupa.
 *
 * <p>Detalhe importante: token ausente ou inválido NÃO barra a requisição
 * aqui — ela segue como anônima e quem decide o que anônimo pode fazer é a
 * configuração de segurança ({@link ConfiguracaoDeSeguranca}). Assim a
 * vitrine pública continua pública e só a escrita exige admin.
 */
@Component
public class FiltroDeAutenticacao extends OncePerRequestFilter {

    private final ServicoDeToken servicoDeToken;
    private final UsuarioRepository usuarios;

    public FiltroDeAutenticacao(ServicoDeToken servicoDeToken, UsuarioRepository usuarios) {
        this.servicoDeToken = servicoDeToken;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta,
            FilterChain cadeia) throws ServletException, IOException {
        String cabecalho = requisicao.getHeader("Authorization");
        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
            String token = cabecalho.substring("Bearer ".length());
            try {
                String email = servicoDeToken.extrairEmail(token);
                // Busca a pessoa no banco (não confia só no token): se a conta
                // foi excluída ou o papel mudou, vale o estado atual.
                usuarios.findByEmail(email).ifPresent(usuario -> {
                    var autenticacao = new UsernamePasswordAuthenticationToken(
                            usuario, null, usuario.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                });
            } catch (RuntimeException tokenInvalido) {
                // Assinatura errada, token vencido ou lixo no cabeçalho:
                // segue anônimo; a rota protegida responde 401/403 depois.
                SecurityContextHolder.clearContext();
            }
        }
        cadeia.doFilter(requisicao, resposta);
    }
}
