package br.com.larissakcarvalho.digitalstore.usuario;

/** Cadastro com e-mail que já existe: conflito (409), igual ao slug repetido. */
public class EmailDuplicadoException extends RuntimeException {

    public EmailDuplicadoException(String email) {
        super("Já existe uma conta com o e-mail " + email);
    }
}
