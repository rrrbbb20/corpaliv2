package cl.corpaliv.contenidos.repository;

import cl.corpaliv.contenidos.model.Categoria;
import cl.corpaliv.contenidos.model.TipoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByTipo(TipoCategoria tipo);
}
