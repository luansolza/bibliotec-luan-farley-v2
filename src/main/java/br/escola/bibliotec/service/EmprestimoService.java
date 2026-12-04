
package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Emprestimo;
import br.escola.bibliotec.model.Livro;
import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.StatusEmprestimo;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LeitorRepository;
import br.escola.bibliotec.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private static final int LIMITE_ATIVOS = 3;
    private static final int PRAZO_EM_DIAS = 7;

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final LeitorRepository leitorRepository;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             LivroRepository livroRepository,
                             LeitorRepository leitorRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.leitorRepository = leitorRepository;
    }

    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAllByOrderByDataEmprestimoDescIdDesc();
    }

    public List<Emprestimo> listarAtrasados() {
        return emprestimoRepository.buscarAtrasados(
                StatusEmprestimo.ATIVO,
                LocalDate.now()
        );
    }

    public List<Emprestimo> listarPorStatus(StatusEmprestimo status) {
        return emprestimoRepository.findByStatusOrderByDataEmprestimoDescIdDesc(
                status
        );
    }

    @Transactional
    public void emprestar(Long livroId, Long leitorId) {

        if (livroId == null) {
            throw new RegraNegocioException("Escolha um livro.");
        }

        if (leitorId == null) {
            throw new RegraNegocioException("Escolha um leitor.");
        }

        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new RegraNegocioException("Livro não encontrado."));

        Leitor leitor = leitorRepository.findById(leitorId)
                .orElseThrow(() -> new RegraNegocioException("Leitor não encontrado."));

        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraNegocioException(
                    "Sem exemplares disponíveis: " + livro.getTitulo()
            );
        }

        long ativos = emprestimoRepository.countByLeitorIdAndStatus(
                leitorId, StatusEmprestimo.ATIVO
        );

        if (ativos >= LIMITE_ATIVOS) {
            throw new RegraNegocioException(
                    "Limite de 3 empréstimos ativos atingido."
            );
        }

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() - 1
        );

        livroRepository.save(livro);

        LocalDate hoje = LocalDate.now();

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor);
        emprestimo.setDataEmprestimo(hoje);
        emprestimo.setDataPrevistaDevolucao(
                hoje.plusDays(PRAZO_EM_DIAS)
        );
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public void devolver(Long id) {

        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() ->
                        new RegraNegocioException("Empréstimo não encontrado."));

        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new RegraNegocioException(
                    "Este empréstimo já foi devolvido."
            );
        }

        Livro livro = emprestimo.getLivro();

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() + 1
        );

        emprestimo.setDataDevolucao(LocalDate.now());
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);

        livroRepository.save(livro);
        emprestimoRepository.save(emprestimo);
    }
}
