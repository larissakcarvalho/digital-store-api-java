package br.com.larissakcarvalho.digitalstore.usuario;

/**
 * Papel de quem usa a loja: cliente navega e compra; admin mexe no catálogo.
 *
 * <p>É um {@code enum} — lista fechada de valores que o compilador confere.
 * No Node isso seria uma string solta ("admin") que um erro de digitação
 * transforma em papel novo sem ninguém perceber; aqui, papel que não existe
 * nem compila. O Spring Security lê o papel como autoridade {@code ROLE_ADMIN}
 * / {@code ROLE_CLIENTE} (ver {@link Usuario#getAuthorities()}).
 */
public enum Papel {
    CLIENTE,
    ADMIN
}
