package br.com.larissakcarvalho.digitalstore.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * As regras da porta da API, num lugar só — o equivalente a espalhar
 * {@code authMiddleware} e {@code adminMiddleware} pelas rotas do Express,
 * só que declarado de forma central e conferido pelo framework.
 *
 * <p>Regras, na ordem em que são avaliadas (a primeira que casa, vale):
 * <ul>
 *   <li>cadastro e login ({@code /auth/**}) são públicos — é a porta de entrada;</li>
 *   <li>leitura do catálogo ({@code GET /produtos/**}) é vitrine pública;</li>
 *   <li>documentação Swagger é pública (quem avalia o projeto lê sem login);</li>
 *   <li>escrita no catálogo (POST/PUT/DELETE) exige papel ADMIN;</li>
 *   <li>qualquer outra rota exige login.</li>
 * </ul>
 *
 * <p>Sem sessão no servidor ({@code STATELESS}): cada requisição prova quem
 * é pelo JWT, igual à API em Node. Por isso o CSRF é desligado — ele protege
 * formulário com cookie de sessão, que aqui não existe.
 */
@Configuration
@EnableWebSecurity
public class ConfiguracaoDeSeguranca {

    private final FiltroDeAutenticacao filtroDeAutenticacao;

    public ConfiguracaoDeSeguranca(FiltroDeAutenticacao filtroDeAutenticacao) {
        this.filtroDeAutenticacao = filtroDeAutenticacao;
    }

    @Bean
    public SecurityFilterChain cadeiaDeFiltros(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessao -> sessao
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/produtos", "/produtos/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/produtos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/produtos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/produtos/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                // O filtro do JWT roda antes do filtro padrão de login por
                // formulário (que nem usamos): é ele quem popula o contexto
                // de segurança a partir do cabeçalho Authorization.
                .addFilterBefore(filtroDeAutenticacao,
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * BCrypt pra guardar senha: hash lento e com sal, feito pra isso.
     * É o mesmo algoritmo que a API em Node usa (bcryptjs) — senha nunca
     * fica em texto puro nem em hash rápido tipo MD5/SHA.
     */
    @Bean
    public PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }
}
