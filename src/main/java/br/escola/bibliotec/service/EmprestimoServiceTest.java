
package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Emprestimo;
import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.Livro;
import br.escola.bibliotec.model.StatusEmprestimo;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LeitorRepository;
import br.escola.bibliotec.repository.LivroRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmprestimoServiceTest {

    private EmprestimoRepository emprestimoRepository;
    private LivroRepository livroRepository;
    private LeitorRepository leitorRepository;

    private EmprestimoService emprestimoService;

    private Livro livro;
    private Leitor leitor;

    @BeforeEach
    void configurar() {
        emprestimoRepository = mock(EmprestimoRepository.class);
        livroRepository = mock(LivroRepository.class);
        leitorRepository = mock(LeitorRepository.class);

        emprestimoService = new EmprestimoService(
                emprestimoRepository,
                livroRepository,
                leitorRepository
        );

        livro = new Livro();
        livro.setTitulo("O Hobbit");
        livro.setQuantidadeDisponivel(3);

        leitor = new Leitor();
    }

    @Test
    void deveRealizarEmprestimoComSucesso() {
        when(livroRepository.findById(1L))
                .thenReturn(Optional.of(livro));

        when(leitorRepository.findById(1L))
                .thenReturn(Optional.of(leitor));

        when(emprestimoRepository.countByLeitorIdAndStatus(
                1L, StatusEmprestimo.ATIVO))
                .thenReturn(0L);

        emprestimoService.emprestar(1L, 1L);

        assertEquals(2, livro.getQuantidadeDisponivel());

        verify(livroRepository).save(livro);
        verify(emprestimoRepository).save(any(Emprestimo.class));
    }

    @Test
    void naoDeveEmprestarSemLivroSelecionado() {
        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.emprestar(null, 1L)
        );
    }

    @Test
    void naoDeveEmprestarSemLeitorSelecionado() {
        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.emprestar(1L, null)
        );
    }

    @Test
    void naoDeveEmprestarSemExemplaresDisponiveis() {
        livro.setQuantidadeDisponivel(0);

        when(livroRepository.findById(1L))
                .thenReturn(Optional.of(livro));

        when(leitorRepository.findById(1L))
                .thenReturn(Optional.of(leitor));

        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.emprestar(1L, 1L)
        );

        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void naoDeveUltrapassarLimiteDeTresEmprestimos() {
        when(livroRepository.findById(1L))
                .thenReturn(Optional.of(livro));

        when(leitorRepository.findById(1L))
                .thenReturn(Optional.of(leitor));

        when(emprestimoRepository.countByLeitorIdAndStatus(
                1L, StatusEmprestimo.ATIVO))
                .thenReturn(3L);

        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.emprestar(1L, 1L)
        );

        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void naoDeveEmprestarLivroInexistente() {
        when(livroRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.emprestar(1L, 1L)
        );
    }

    @Test
    void naoDeveEmprestarParaLeitorInexistente() {
        when(livroRepository.findById(1L))
                .thenReturn(Optional.of(livro));

        when(leitorRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.emprestar(1L, 1L)
        );
    }

    @Test
    void deveDefinirPrazoDeSeteDias() {
        when(livroRepository.findById(1L))
                .thenReturn(Optional.of(livro));

        when(leitorRepository.findById(1L))
                .thenReturn(Optional.of(leitor));

        when(emprestimoRepository.countByLeitorIdAndStatus(
                1L, StatusEmprestimo.ATIVO))
                .thenReturn(0L);

        emprestimoService.emprestar(1L, 1L);

        ArgumentCaptor<Emprestimo> captor =
                ArgumentCaptor.forClass(Emprestimo.class);

        verify(emprestimoRepository).save(captor.capture());

        Emprestimo emprestimo = captor.getValue();

        assertEquals(LocalDate.now(), emprestimo.getDataEmprestimo());
        assertEquals(
                LocalDate.now().plusDays(7),
                emprestimo.getDataPrevistaDevolucao()
        );
        assertEquals(StatusEmprestimo.ATIVO, emprestimo.getStatus());
    }

    @Test
    void deveDevolverLivroComSucesso() {
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        when(emprestimoRepository.findById(1L))
                .thenReturn(Optional.of(emprestimo));

        emprestimoService.devolver(1L);

        assertEquals(4, livro.getQuantidadeDisponivel());
        assertEquals(StatusEmprestimo.DEVOLVIDO, emprestimo.getStatus());
        assertEquals(LocalDate.now(), emprestimo.getDataDevolucao());

        verify(livroRepository).save(livro);
        verify(emprestimoRepository).save(emprestimo);
    }

    @Test
    void naoDeveDevolverEmprestimoInexistente() {
        when(emprestimoRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.devolver(1L)
        );
    }

    @Test
    void naoDeveDevolverLivroJaDevolvido() {
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);

        when(emprestimoRepository.findById(1L))
                .thenReturn(Optional.of(emprestimo));

        assertThrows(
                RegraNegocioException.class,
                () -> emprestimoService.devolver(1L)
        );
    }

    @Test
    void deveListarTodosOsEmprestimos() {
        when(emprestimoRepository.findAllByOrderByDataEmprestimoDescIdDesc())
                .thenReturn(List.of(new Emprestimo()));

        List<Emprestimo> resultado = emprestimoService.listarTodos();

        assertEquals(1, resultado.size());
    }

    @Test
    void deveListarEmprestimosPorStatus() {
        when(emprestimoRepository.findByStatusOrderByDataEmprestimoDescIdDesc(
                StatusEmprestimo.ATIVO))
                .thenReturn(List.of(new Emprestimo()));

        List<Emprestimo> resultado =
                emprestimoService.listarPorStatus(StatusEmprestimo.ATIVO);

        assertEquals(1, resultado.size());
    }

    @Test
    void deveConsultarEmprestimosAtrasados() {
        when(emprestimoRepository.buscarAtrasados(
                StatusEmprestimo.ATIVO,
                LocalDate.now()))
                .thenReturn(List.of());

        List<Emprestimo> resultado = emprestimoService.listarAtrasados();

        assertTrue(resultado.isEmpty());

        verify(emprestimoRepository).buscarAtrasados(
                StatusEmprestimo.ATIVO,
                LocalDate.now()
        );
    }
}
