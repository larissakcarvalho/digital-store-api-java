package br.com.larissakcarvalho.digitalstore.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Usuário da loja — entidade JPA e, ao mesmo tempo, o {@code UserDetails}
 * que o Spring Security entende.
 *
 * <p>Implementar {@code UserDetails} é assinar o contrato que o framework
 * espera: "me diga o nome de login, a senha (já com hash) e as autoridades".
 * É o equivalente ao objeto {@code req.user} que o middleware de autenticação
 * da API em Node montava na mão — aqui quem monta é o Spring, a partir desta
 * classe.
 *
 * <p>A senha guardada aqui NUNCA é a senha digitada: é o hash BCrypt dela
 * (ver {@code UsuarioService}). Banco vazado não entrega senha de ninguém.
 */
@Entity
@Table(name = "usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    /** E-mail é o login: único no banco, igual à loja em Node. */
    @Column(unique = true, nullable = false)
    private String email;

    /** Hash BCrypt da senha — nunca a senha em texto puro. */
    @Column(nullable = false)
    private String senhaHash;

    /** Enum gravado como texto ("ADMIN"), não como número: legível no banco. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Papel papel;

    /** Construtor vazio que o JPA exige pra remontar a entidade do banco. */
    protected Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash, Papel papel) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.papel = papel;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public Papel getPapel() {
        return papel;
    }

    /** Promove/rebaixa a conta (usado pelo semeador de admin inicial). */
    public void setPapel(Papel papel) {
        this.papel = papel;
    }

    /**
     * Autoridades no formato do Spring Security: o papel vira
     * {@code ROLE_ADMIN}/{@code ROLE_CLIENTE}. É esse prefixo {@code ROLE_}
     * que o {@code hasRole("ADMIN")} da configuração de segurança procura.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + papel.name()));
    }

    /** O "username" do Spring Security aqui é o e-mail. */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return senhaHash;
    }
}
