package br.com.larissakcarvalho.digitalstore.produto;

/**
 * Exceção de domínio pra "já existe produto com esse slug".
 *
 * <p>Slug é único no catálogo (a coluna tem {@code unique = true}), mas quem
 * tenta repetir merece um erro claro — 409 Conflict com o slug na mensagem —
 * e não o erro cru de constraint do banco virando 500. O serviço confere
 * antes de gravar e lança esta exceção; o tratador global traduz pra HTTP.
 * A constraint no banco continua existindo como última linha de defesa
 * (corrida entre duas requisições simultâneas, por exemplo).
 */
public class SlugDuplicadoException extends RuntimeException {

    public SlugDuplicadoException(String slug) {
        super("Já existe um produto com o slug: " + slug);
    }
}
