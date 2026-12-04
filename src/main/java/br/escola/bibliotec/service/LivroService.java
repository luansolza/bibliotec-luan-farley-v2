
package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Livro;
import br.escola.bibliotec.model.StatusEmprestimo;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(LivroRepository livroRepository,
                        EmprestimoRepository emprestimoRepository) {
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Livro> listarTodos() {
        return livroRepository.findAllByOrderByTituloAsc();
    }

    public List<Livro> buscar(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return listarTodos();
        }

        return livroRepository.findByTituloContainingIgnoreCaseOrderByTituloAsc(
                titulo.trim());
    }

    public boolean isbnJaExiste(Livro livro) {
        String isbn = livro.getIsbn();

        if (isbn == null || isbn.isBlank()) {
            return false;
        }

        return livroRepository.findByIsbn(isbn)
                .filter(existente ->
                        !existente.getId().equals(livro.getId()))
                .isPresent();
    }

    @Transactional
    public void salvar(Livro livro) {

        if (livro.getTitulo() != null) {
            livro.setTitulo(livro.getTitulo().trim());
        }

        if (livro.getAutor() != null) {
            livro.setAutor(livro.getAutor().trim());
        }

        if (livro.getQuantidadeTotal() == null ||
                livro.getQuantidadeTotal() < 1) {
            throw new RegraNegocioException(
                    "A quantidade total deve ser no mínimo 1.");
        }

        if (livro.getId() == null) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());
        } else {

            long ativos = emprestimoRepository.countByLivroIdAndStatus(
                    livro.getId(),
                    StatusEmprestimo.ATIVO
            );

            if (livro.getQuantidadeTotal() < ativos) {
                throw new RegraNegocioException(
                        "O total não pode ser menor que os "
                                + ativos + " exemplares emprestados."
                );
            }

            livro.setQuantidadeDisponivel(
                    (int) (livro.getQuantidadeTotal() - ativos)
            );
        }

        livroRepository.save(livro);
    }

    @Transactional
    public void excluir(Long id) {
        long emprestimos = emprestimoRepository.countByLivroId(id);

        if (emprestimos > 0) {
            throw new RegraNegocioException(
                    "Não é possível excluir este livro porque existem empréstimos registrados."
            );
        }

        livroRepository.deleteById(id);
    }

    public boolean possuiLivros(Long categoriaId) {
        return livroRepository.existsByCategoriaId(categoriaId);
    }

    public Optional<Livro> buscarPorId(Long id) {
        return livroRepository.findById(id);
    }
}
