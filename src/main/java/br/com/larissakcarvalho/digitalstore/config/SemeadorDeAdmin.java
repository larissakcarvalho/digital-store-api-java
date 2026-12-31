package br.com.larissakcarvalho.digitalstore.config;

import br.com.larissakcarvalho.digitalstore.usuario.Papel;
import br.com.larissakcarvalho.digitalstore.usuario.Usuario;
import br.com.larissakcarvalho.digitalstore.usuario.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria o admin inicial a partir das variáveis de ambiente
 * {@code ADMIN_EMAIL} e {@code ADMIN_SENHA}, só se ele ainda não existir.
 *
 * <p>É a resposta pra pergunta "se cadastro público só cria cliente, quem é
 * o primeiro admin?" — sem precisar de SQL manual nem de senha padrão
 * conhecida no código (senha padrão em repo público é porta aberta).
 * Sem as variáveis definidas, ninguém é criado e a escrita fica fechada
 * até a dona da loja configurar.
 */
@Component
public class SemeadorDeAdmin implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificadorDeSenha;
    private final String adminEmail;
    private final String adminSenha;

    public SemeadorDeAdmin(UsuarioRepository usuarios, PasswordEncoder codificadorDeSenha,
            @Value("${app.admin.email:}") String adminEmail,
            @Value("${app.admin.senha:}") String adminSenha) {
        this.usuarios = usuarios;
        this.codificadorDeSenha = codificadorDeSenha;
        this.adminEmail = adminEmail;
        this.adminSenha = adminSenha;
    }

    @Override
    public void run(String... args) {
        if (adminEmail.isBlank() || adminSenha.isBlank()) {
            return;
        }
        String email = adminEmail.trim().toLowerCase();
        if (!usuarios.existsByEmail(email)) {
            usuarios.save(new Usuario("Admin", email,
                    codificadorDeSenha.encode(adminSenha), Papel.ADMIN));
        }
    }
}
