package br.escola.bibliotec.service;

import br.escola.bibliotec.model.Categoria;
import br.escola.bibliotec.repository.CategoriaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    // Verifica se o nome já existe
    public boolean nomeJaExiste(Categoria categoria) {
        return categoriaRepository.findByNomeIgnoreCase(categoria.getNome())
                .filter(c -> !c.getId().equals(categoria.getId()))
                .isPresent();
    }

    // Salva removendo os espaços das pontas
    public Categoria salvar(Categoria categoria) {
        categoria.setNome(categoria.getNome().trim());

        return categoriaRepository.save(categoria);
    }

    public void excluir(Long id) {
        categoriaRepository.deleteById(id);
    }
}