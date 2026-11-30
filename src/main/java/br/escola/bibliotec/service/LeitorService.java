
package br.escola.bibliotec.service;

import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;

    public LeitorService(LeitorRepository leitorRepository) {
        this.leitorRepository = leitorRepository;
    }

    public List<Leitor> listarTodos() {
        return leitorRepository.findAllByOrderByNomeAsc();
    }

    public Optional<Leitor> buscarPorId(Long id) {
        return leitorRepository.findById(id);
    }

    public boolean matriculaJaExiste(Leitor leitor) {
        Optional<Leitor> existente =
                leitorRepository.findByMatricula(leitor.getMatricula());

        return existente.isPresent()
                && (leitor.getId() == null
                || !existente.get().getId().equals(leitor.getId()));
    }

    public Leitor salvar(Leitor leitor) {
        leitor.setNome(leitor.getNome().trim());
        leitor.setMatricula(leitor.getMatricula().trim());

        return leitorRepository.save(leitor);
    }

    public void excluir(Long id) {
        leitorRepository.deleteById(id);
    }
}
