package br.com.larissakcarvalho.digitalstore.produto;

/**
 * Exceção de domínio pra "esse produto não existe".
 *
 * <p>Estende {@link RuntimeException} (exceção não verificada): não obriga
 * todo método do caminho a declarar {@code throws}, igual ao {@code throw} do
 * JavaScript. É o equivalente ao AppError da API em Node — um erro com
 * significado próprio, que o tratador global traduz pra resposta HTTP.
 */
public class ProdutoNaoEncontradoException extends RuntimeException {

    public ProdutoNaoEncontradoException(Long id) {
        super("Produto não encontrado: id " + id);
    }
}
