package co.edu.univalle.reservas.repository;

import co.edu.univalle.reservas.entity.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

/** Solo lectura: canchas-service es el dueño de la tabla. */
public interface CanchaRepository extends JpaRepository<Cancha, Long> {
}
