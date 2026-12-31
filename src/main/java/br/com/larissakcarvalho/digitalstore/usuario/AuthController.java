package br.com.larissakcarvalho.digitalstore.usuario;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de entrada da loja: {@code POST /auth/cadastro} e
 * {@code POST /auth/login}, espelhando a API em Node.
 *
 * <p>As duas devolvem o mesmo formato — {@code { "token": "..." }} — e o
 * cliente guarda o token e manda no cabeçalho {@code Authorization: Bearer}
 * nas próximas chamadas. DTOs são records aninhados aqui porque só servem a
 * este controller; validação declarativa igual à do CRUD de produtos.
 */
@Tag(name = "Autenticação", description = "Cadastro e login com JWT")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    /**
     * Dados do cadastro. Senha de 8 a 72 caracteres: o BCrypt ignora o que
     * passa de 72 bytes, então aceitar mais daria falsa sensação de senha
     * mais forte (o teto em bytes é conferido no serviço, porque acento
     * ocupa 2 bytes). Nome/e-mail com teto para estouro virar 400, não
     * erro de banco.
     */
    public record CadastroRequisicao(
            @NotBlank(message = "nome é obrigatório")
            @Size(max = 120, message = "nome deve ter no máximo 120 caracteres") String nome,
            @NotBlank(message = "e-mail é obrigatório")
            @Email(message = "e-mail inválido")
            @Size(max = 255, message = "e-mail deve ter no máximo 255 caracteres") String email,
            @NotBlank(message = "senha é obrigatória")
            @Size(min = 8, max = 72,
                    message = "senha precisa ter de 8 a 72 caracteres") String senha) {
    }

    /** Dados do login. */
    public record LoginRequisicao(
            @NotBlank(message = "e-mail é obrigatório")
            @Email(message = "e-mail inválido")
            @Size(max = 255, message = "e-mail deve ter no máximo 255 caracteres") String email,
            // Sem mínimo no login (senha antiga curta ainda entra), mas com
            // o mesmo teto de 72: acima disso nunca é a senha cadastrada e
            // nem vale gastar o BCrypt conferindo.
            @NotBlank(message = "senha é obrigatória")
            @Size(max = 72, message = "senha deve ter no máximo 72 caracteres") String senha) {
    }

    /** Resposta única das duas rotas: o JWT da sessão. */
    public record TokenResposta(String token) {
    }

    @Operation(summary = "Cadastra cliente e devolve o token")
    @PostMapping("/cadastro")
    public ResponseEntity<TokenResposta> cadastrar(
            @Valid @RequestBody CadastroRequisicao dados) {
        String token = service.cadastrar(dados.nome(), dados.email(), dados.senha());
        return ResponseEntity.status(HttpStatus.CREATED).body(new TokenResposta(token));
    }

    @Operation(summary = "Login: devolve o token da sessão")
    @PostMapping("/login")
    public TokenResposta entrar(@Valid @RequestBody LoginRequisicao dados) {
        return new TokenResposta(service.entrar(dados.email(), dados.senha()));
    }
}
