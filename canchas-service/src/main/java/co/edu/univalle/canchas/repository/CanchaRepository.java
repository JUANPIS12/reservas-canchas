package co.edu.univalle.canchas.repository;

import co.edu.univalle.canchas.entity.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CanchaRepository extends JpaRepository<Cancha, Long> {

    List<Cancha> findByActivaOrderByIdAsc(boolean activa);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
