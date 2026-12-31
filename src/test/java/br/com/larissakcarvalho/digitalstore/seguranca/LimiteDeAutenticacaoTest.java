package br.com.larissakcarvalho.digitalstore.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * Prova o teto de tentativas sem passar pela suíte inteira: a 11ª
 * tentativa de login na mesma conta (janela de 15min, teto 10) é 429 com
 * Retry-After, e as 10 primeiras seguem para o próximo filtro.
 */
class LimiteDeAutenticacaoTest {

    @Test
    void decimaPrimeiraTentativaNaMesmaContaEh429() throws Exception {
        LimiteDeAutenticacao filtro = new LimiteDeAutenticacao();
        AtomicInteger seguiram = new AtomicInteger();
        MockHttpServletResponse ultima = null;
        for (int tentativa = 1; tentativa <= 11; tentativa++) {
            MockHttpServletRequest requisicao = new MockHttpServletRequest("POST", "/auth/login");
            requisicao.setRemoteAddr("203.0.113.10");
            requisicao.setContentType("application/json");
            requisicao.setContent(
                    "{\"email\":\"alvo@teste.local\",\"senha\":\"errada123\"}"
                            .getBytes(StandardCharsets.UTF_8));
            ultima = new MockHttpServletResponse();
            filtro.doFilter(requisicao, ultima,
                    (req, res) -> seguiram.incrementAndGet());
        }
        assertEquals(10, seguiram.get());
        assertEquals(429, ultima.getStatus());
        assertNotNull(ultima.getHeader("Retry-After"));
    }
}
