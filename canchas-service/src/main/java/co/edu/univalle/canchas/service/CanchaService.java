package co.edu.univalle.canchas.service;

import co.edu.univalle.canchas.dto.CanchaRequest;
import co.edu.univalle.canchas.dto.CanchaResponse;
import co.edu.univalle.canchas.entity.Cancha;
import co.edu.univalle.canchas.exception.ConflictoException;
import co.edu.univalle.canchas.exception.RecursoNoEncontradoException;
import co.edu.univalle.canchas.repository.CanchaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CanchaService {

    private final CanchaRepository repository;

    public CanchaService(CanchaRepository repository) {
        this.repository = repository;
    }

    /** activa = null devuelve todas; true/false filtra. */
    public List<CanchaResponse> listar(Boolean activa) {
        List<Cancha> canchas = (activa == null)
                ? repository.findAll(Sort.by("id"))
                : repository.findByActivaOrderByIdAsc(activa);
        return canchas.stream().map(CanchaResponse::from).toList();
    }

    public CanchaResponse obtener(Long id) {
        return CanchaResponse.from(buscar(id));
    }

    @Transactional
    public CanchaResponse crear(CanchaRequest req) {
        String nombre = req.nombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe una cancha llamada " + nombre);
        }
        Cancha c = new Cancha();
        aplicar(c, req, nombre);
        return CanchaResponse.from(repository.save(c));
    }

    @Transactional
    public CanchaResponse actualizar(Long id, CanchaRequest req) {
        Cancha c = buscar(id);
        String nombre = req.nombre().trim();
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya existe otra cancha llamada " + nombre);
        }
        aplicar(c, req, nombre);
        return CanchaResponse.from(repository.save(c));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private void aplicar(Cancha c, CanchaRequest req, String nombre) {
        c.setNombre(nombre);
        c.setTipo(req.tipo());
        c.setPrecioHora(req.precioHora());
        c.setDescripcion(req.descripcion());
        c.setActiva(req.activa() == null || req.activa());
    }

    private Cancha buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la cancha con id " + id));
    }
}
