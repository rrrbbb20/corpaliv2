package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.dto.IndicadorRequest;
import cl.corpaliv.contenidos.exception.RecursoNoEncontradoException;
import cl.corpaliv.contenidos.model.IndicadorImpacto;
import cl.corpaliv.contenidos.repository.IndicadorImpactoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IndicadorService {

    private final IndicadorImpactoRepository repo;

    public IndicadorService(IndicadorImpactoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<IndicadorImpacto> listar(boolean esAdmin) {
        return esAdmin ? repo.findAll() : repo.findByPublicadoTrue();
    }

    @Transactional(readOnly = true)
    public IndicadorImpacto obtener(Long id, boolean esAdmin) {
        IndicadorImpacto indicador = buscar(id);
        if (!esAdmin && !indicador.isPublicado()) {
            throw new RecursoNoEncontradoException("Indicador no encontrado: " + id);
        }
        return indicador;
    }

    @Transactional
    public IndicadorImpacto crear(IndicadorRequest request) {
        return repo.save(new IndicadorImpacto(
                request.nombre(),
                request.descripcion(),
                request.valor(),
                request.unidad(),
                request.periodo(),
                request.fuente(),
                request.publicado()));
    }

    @Transactional
    public IndicadorImpacto actualizar(Long id, IndicadorRequest request) {
        IndicadorImpacto indicador = buscar(id);
        indicador.setNombre(request.nombre());
        indicador.setDescripcion(request.descripcion());
        indicador.setValor(request.valor());
        indicador.setUnidad(request.unidad());
        indicador.setPeriodo(request.periodo());
        indicador.setFuente(request.fuente());
        indicador.setPublicado(request.publicado());
        return repo.save(indicador);
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    private IndicadorImpacto buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Indicador no encontrado: " + id));
    }
}
