package co.edu.univalle.usuarios.service;

import co.edu.univalle.usuarios.dto.LoginRequest;
import co.edu.univalle.usuarios.dto.UsuarioCreateRequest;
import co.edu.univalle.usuarios.dto.UsuarioResponse;
import co.edu.univalle.usuarios.dto.UsuarioUpdateRequest;
import co.edu.univalle.usuarios.entity.Usuario;
import co.edu.univalle.usuarios.exception.ConflictoException;
import co.edu.univalle.usuarios.exception.CredencialesInvalidasException;
import co.edu.univalle.usuarios.exception.RecursoNoEncontradoException;
import co.edu.univalle.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.from(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest req) {
        String email = normalizar(req.email());
        if (repository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un usuario con el email " + email);
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setTelefono(req.telefono());
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setRol(req.rol());
        return UsuarioResponse.from(repository.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req) {
        Usuario u = buscar(id);
        String email = normalizar(req.email());
        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictoException("Ya existe otro usuario con el email " + email);
        }
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setTelefono(req.telefono());
        u.setRol(req.rol());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.from(repository.save(u));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    public UsuarioResponse login(LoginRequest req) {
        Usuario u = repository.findByEmail(normalizar(req.email()))
                .filter(x -> passwordEncoder.matches(req.password(), x.getPassword()))
                .orElseThrow(() -> new CredencialesInvalidasException("Email o contraseña incorrectos"));
        return UsuarioResponse.from(u);
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    private static String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
