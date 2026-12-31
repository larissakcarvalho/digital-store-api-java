package br.com.larissakcarvalho.digitalstore.produto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes unitários do serviço de produtos: regra de negócio isolada, com o
 * repositório mockado (Mockito é o jest.mock daqui). Diferente dos testes de
 * rota (MockMvc + H2), aqui nada de Spring nem banco — é rápido e aponta
 * exatamente qual regra quebrou.
 */
@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @InjectMocks
    private ProdutoService service;

    private ProdutoRequisicao dadosValidos() {
        return new ProdutoRequisicao("Boné Trucker", "bone-trucker", "Aba curva.",
                new BigDecimal("79.90"), new BigDecimal("59.90"), 25,
                "/bone-trucker.jpeg", List.of("U"));
    }

    @Test
    void criarComSlugRepetidoLancaConflitoENaoGrava() {
        when(repository.existsBySlug("bone-trucker")).thenReturn(true);
        assertThrows(SlugDuplicadoException.class, () -> service.criar(dadosValidos()));
        verify(repository, never()).save(any());
    }

    @Test
    void criarComDescontoMaiorQuePrecoLancaDadosInvalidos() {
        ProdutoRequisicao dados = new ProdutoRequisicao("Boné", "bone", null,
                new BigDecimal("50.00"), new BigDecimal("60.00"), 10, null, List.of());
        assertThrows(DadosInvalidosException.class, () -> service.criar(dados));
        verify(repository, never()).save(any());
    }

    @Test
    void detalharInexistenteLancaNaoEncontrado() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        ProdutoNaoEncontradoException excecao = assertThrows(
                ProdutoNaoEncontradoException.class, () -> service.detalhar(999L));
        assertEquals("Produto não encontrado: id 999", excecao.getMessage());
    }

    @Test
    void excluirInexistenteLancaNaoEncontradoENaoApaga() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ProdutoNaoEncontradoException.class, () -> service.excluir(999L));
        verify(repository, never()).delete(any());
    }
}
