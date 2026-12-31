package br.com.larissakcarvalho.digitalstore.seguranca;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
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
    private final LimiteDeAutenticacao limiteDeAutenticacao;
    private final List<String> origensPermitidas;
    private final boolean swaggerHabilitado;

    public ConfiguracaoDeSeguranca(FiltroDeAutenticacao filtroDeAutenticacao,
            LimiteDeAutenticacao limiteDeAutenticacao,
            // Allowlist de CORS por ambiente (CORS_ORIGENS, separadas por
            // vírgula): sem ela, só o front local de desenvolvimento. Nunca
            // "*": qualquer site leria as respostas no navegador da visita.
            @Value("${app.cors.origens:http://localhost:4200}") String origens,
            // Swagger é vitrine de portfólio, mas tem chave de desligamento
            // (SWAGGER_ENABLED=false) para quando houver dado de verdade.
            @Value("${app.swagger.habilitado:true}") boolean swaggerHabilitado) {
        this.filtroDeAutenticacao = filtroDeAutenticacao;
        this.limiteDeAutenticacao = limiteDeAutenticacao;
        this.origensPermitidas = Arrays.stream(origens.split(","))
                .map(String::trim).filter(origem -> !origem.isBlank()).toList();
        this.swaggerHabilitado = swaggerHabilitado;
    }

    @Bean
    public SecurityFilterChain cadeiaDeFiltros(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(fonteDeCors()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessao -> sessao
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/produtos", "/produtos/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**")
                        .access((autenticacao, contexto) -> new org.springframework.security
                                .authorization.AuthorizationDecision(swaggerHabilitado))
                        .requestMatchers(HttpMethod.POST, "/produtos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/produtos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/produtos/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                // O filtro do JWT roda antes do filtro padrão de login por
                // formulário (que nem usamos): é ele quem popula o contexto
                // de segurança a partir do cabeçalho Authorization.
                .addFilterBefore(filtroDeAutenticacao,
                        UsernamePasswordAuthenticationFilter.class)
                // Limite de tentativas antes de qualquer regra de acesso:
                // cadastro/login são públicos, então é ele quem segura a
                // força bruta (ver LimiteDeAutenticacao).
                .addFilterBefore(limiteDeAutenticacao,
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * CORS por allowlist: só as origens de {@code CORS_ORIGENS} leem as
     * respostas no navegador. Sem a variável, só o Angular local (4200) —
     * publicado em outra origem, o front entra na lista pelo ambiente, sem
     * recompilar. Autenticação é Bearer (sem cookie), então credenciais
     * de CORS ficam desligadas.
     */
    private CorsConfigurationSource fonteDeCors() {
        CorsConfiguration configuracao = new CorsConfiguration();
        configuracao.setAllowedOrigins(origensPermitidas);
        configuracao.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracao.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuracao.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", configuracao);
        return fonte;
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
