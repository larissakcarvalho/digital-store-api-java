package br.com.larissakcarvalho.digitalstore.usuario;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de usuários: a consulta nasce do nome do método, igual ao de
 * produtos. {@code findByEmail} vira {@code SELECT ... WHERE email = ?} sem
 * escrever SQL — e devolve {@code Optional} porque e-mail pode não existir.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
