package br.com.larissakcarvalho.digitalstore.seguranca;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Limite de tentativas em cadastro e login ({@code POST /auth/**}).
 *
 * <p>Sem limite, força bruta e credential stuffing só esbarravam no custo
 * do BCrypt — que vira custo de CPU do servidor. Os tetos espelham os da
 * API em Node: login 20/15min por IP e 10/15min por conta (e-mail do
 * corpo, para ataque distribuído contra uma conta só), cadastro 10/h por
 * IP. Passou do teto: 429 com {@code Retry-After}, no mesmo envelope de
 * erro da API.
 *
 * <p>A contagem fica na memória do processo: com várias instâncias, cada
 * uma conta separado (melhor esforço, igual ao Node). Loja de verdade
 * usaria contador compartilhado (Redis); aqui fecha o buraco sem serviço
 * novo. O corpo é guardado em memória (só nestas rotas, JSON pequeno) para
 * achar o e-mail da chave por conta e ainda entregar o mesmo JSON ao
 * controller.
 */
@Component
public class LimiteDeAutenticacao extends OncePerRequestFilter {

    /** Janela fixa por chave: quantas tentativas e quando a janela vence. */
    private record Janela(int tentativas, Instant venceEm) {
    }

    private static final Pattern EMAIL_NO_CORPO =
            Pattern.compile("\"email\"\\s*:\\s*\"([^\"]{1,255})\"");

    private final Map<String, Janela> janelas = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest requisicao) {
        return !"POST".equals(requisicao.getMethod())
                || !requisicao.getRequestURI().startsWith("/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta,
            FilterChain cadeia) throws ServletException, IOException {
        // Corpo guardado em memória: permite ler o e-mail aqui e o
        // controller reler o mesmo JSON depois (o stream original só se
        // lê uma vez).
        byte[] corpo = requisicao.getInputStream().readAllBytes();
        HttpServletRequest comCorpo = new RequisicaoComCorpo(requisicao, corpo);
        String caminho = requisicao.getRequestURI();
        String ip = requisicao.getRemoteAddr();

        boolean login = caminho.endsWith("/login");
        // Tetos por IP: login mais apertado que cadastro, igual ao Node.
        long esperaIp = registrar("ip:" + caminho + ":" + ip,
                login ? 20 : 10, login ? 15 * 60 : 60 * 60);
        long esperaConta = 0;
        if (login) {
            String email = emailDoCorpo(corpo);
            if (!email.isBlank()) {
                esperaConta = registrar("conta:" + email, 10, 15 * 60);
            }
        }
        long espera = Math.max(esperaIp, esperaConta);
        if (espera > 0) {
            resposta.setStatus(429);
            resposta.setHeader("Retry-After", String.valueOf(espera));
            resposta.setContentType("application/json;charset=UTF-8");
            resposta.getWriter().write(
                    "{\"status\":429,\"mensagem\":\"Muitas tentativas. "
                            + "Tente novamente mais tarde.\"}");
            return;
        }
        cadeia.doFilter(comCorpo, resposta);
    }

    /**
     * Conta uma tentativa na janela da chave. Devolve 0 se pode seguir ou
     * os segundos até a janela vencer, se estourou o teto.
     */
    private long registrar(String chave, int maximo, int janelaSegundos) {
        Instant agora = Instant.now();
        // Faxina oportunista: sem ela, chaves vencidas acumulariam para
        // sempre num processo longevo (um IP/e-mail por entrada).
        if (janelas.size() > 10_000) {
            janelas.entrySet().removeIf(entrada -> entrada.getValue().venceEm().isBefore(agora));
        }
        Janela atual = janelas.compute(chave, (k, existente) -> {
            if (existente == null || existente.venceEm().isBefore(agora)) {
                return new Janela(1, agora.plusSeconds(janelaSegundos));
            }
            return new Janela(existente.tentativas() + 1, existente.venceEm());
        });
        if (atual.tentativas() > maximo) {
            return Math.max(1, atual.venceEm().getEpochSecond() - agora.getEpochSecond());
        }
        return 0;
    }

    /**
     * Requisição que devolve o corpo guardado quantas vezes pedirem: cada
     * {@code getInputStream()} abre um stream novo sobre os mesmos bytes,
     * então o controller lê o JSON como se o filtro nunca tivesse lido.
     */
    private static class RequisicaoComCorpo extends HttpServletRequestWrapper {
        private final byte[] corpo;

        RequisicaoComCorpo(HttpServletRequest requisicao, byte[] corpo) {
            super(requisicao);
            this.corpo = corpo;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream bytes = new ByteArrayInputStream(corpo);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return bytes.read();
                }

                @Override
                public boolean isFinished() {
                    return bytes.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener listener) {
                    // Leitura síncrona apenas: quem consome é o Jackson.
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(
                    new ByteArrayInputStream(corpo), StandardCharsets.UTF_8));
        }

        @Override
        public int getContentLength() {
            return corpo.length;
        }

        @Override
        public long getContentLengthLong() {
            return corpo.length;
        }
    }

    /** E-mail normalizado do JSON, só para a chave do teto por conta. */
    private String emailDoCorpo(byte[] corpo) {
        Matcher achado = EMAIL_NO_CORPO.matcher(new String(corpo, StandardCharsets.UTF_8));
        return achado.find() ? achado.group(1).trim().toLowerCase() : "";
    }
}
