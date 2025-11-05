package tecsup.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import tecsup.domain.entities.Curso;

public interface CursoRepository extends JpaRepository<Curso, Long> {
}