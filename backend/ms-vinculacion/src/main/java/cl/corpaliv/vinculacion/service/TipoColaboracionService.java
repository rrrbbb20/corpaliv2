package cl.corpaliv.vinculacion.service;

import cl.corpaliv.vinculacion.model.TipoColaboracion;
import cl.corpaliv.vinculacion.repository.TipoColaboracionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoColaboracionService {

    private final TipoColaboracionRepository repo;

    public TipoColaboracionService(TipoColaboracionRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<TipoColaboracion> listar() {
        return repo.findAllByOrderByNombreAsc();
    }
}
