package tecsup.services.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tecsup.domain.entities.Curso;
import tecsup.persistence.CursoRepository;
import tecsup.services.CursoService;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CursoServiceImpl implements CursoService {

    private final CursoRepository repo;

    public CursoServiceImpl(CursoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Curso> listar() {
        return repo.findAll();
    }

    @Override
    public Optional<Curso> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public Curso guardar(Curso curso) {
        return repo.save(curso);
    }

    @Override
    public void eliminar(Long id) {
        repo.deleteById(id);
    }
}