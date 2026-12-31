package br.com.larissakcarvalho.digitalstore.usuario;

import br.com.larissakcarvalho.digitalstore.seguranca.ServicoDeToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regra de cadastro e login.
 *
 * <p>Cadastro sempre cria CLIENTE — papel de admin nunca nasce de formulário
 * público (senão qualquer pessoa vira admin da loja). O admin inicial nasce
 * das variáveis de ambiente na primeira subida (ver {@code SemeadorDeAdmin}).
 *
 * <p>Login com e-mail inexistente e login com senha errada devolvem o MESMO
 * erro genérico: dizer "esse e-mail não existe" entrega pra quem ataca quais
 * contas valem o esforço.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificadorDeSenha;
    private final ServicoDeToken servicoDeToken;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder codificadorDeSenha,
            ServicoDeToken servicoDeToken) {
        this.usuarios = usuarios;
        this.codificadorDeSenha = codificadorDeSenha;
        this.servicoDeToken = servicoDeToken;
    }

    /** Cadastra cliente novo e já devolve o token: cadastrou, entrou. */
    @Transactional
    public String cadastrar(String nome, String email, String senha) {
        String emailNormalizado = email.trim().toLowerCase();
        if (usuarios.existsByEmail(emailNormalizado)) {
            throw new EmailDuplicadoException(emailNormalizado);
        }
        Usuario usuario = new Usuario(nome.trim(), emailNormalizado,
                codificadorDeSenha.encode(senha), Papel.CLIENTE);
        usuarios.save(usuario);
        return servicoDeToken.gerarToken(usuario);
    }

    /** Confere e-mail e senha e devolve o JWT da sessão. */
    @Transactional(readOnly = true)
    public String entrar(String email, String senha) {
        Usuario usuario = usuarios.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));
        if (!codificadorDeSenha.matches(senha, usuario.getPassword())) {
            throw new BadCredentialsException("E-mail ou senha inválidos");
        }
        return servicoDeToken.gerarToken(usuario);
    }
}
