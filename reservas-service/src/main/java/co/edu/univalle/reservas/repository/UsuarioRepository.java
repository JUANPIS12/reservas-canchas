package co.edu.univalle.reservas.repository;

import co.edu.univalle.reservas.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

/** Solo lectura: usuarios-service es el dueño de la tabla. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
