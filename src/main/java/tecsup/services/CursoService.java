package tecsup.services;

import tecsup.domain.entities.Curso;

import java.util.List;
import java.util.Optional;

public interface CursoService {
    List<Curso> listar();
    Optional<Curso> buscarPorId(Long id);
    Curso guardar(Curso curso);
    void eliminar(Long id);
}