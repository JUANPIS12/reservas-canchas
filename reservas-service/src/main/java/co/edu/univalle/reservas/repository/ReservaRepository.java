package co.edu.univalle.reservas.repository;

import co.edu.univalle.reservas.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByCanchaIdAndFechaOrderByHoraInicioAsc(Long canchaId, LocalDate fecha);

    List<Reserva> findByCanchaIdOrderByFechaAscHoraInicioAsc(Long canchaId);

    List<Reserva> findByFechaOrderByHoraInicioAsc(LocalDate fecha);

    List<Reserva> findByUsuarioIdOrderByFechaAscHoraInicioAsc(Long usuarioId);

    /**
     * ¿Hay otra reserva NO cancelada de la misma cancha y fecha cuyo horario se cruce?
     * Dos intervalos [a,b) y [c,d) se cruzan si a < d y c < b.
     * excluirId permite ignorar la propia reserva al editarla (usar -1 al crear).
     */
    @Query("""
            select count(r) > 0 from Reserva r
            where r.cancha.id = :canchaId
              and r.fecha = :fecha
              and r.estado <> co.edu.univalle.reservas.entity.EstadoReserva.CANCELADA
              and r.horaInicio < :horaFin
              and r.horaFin > :horaInicio
              and r.id <> :excluirId
            """)
    boolean existeCruce(@Param("canchaId") Long canchaId,
                        @Param("fecha") LocalDate fecha,
                        @Param("horaInicio") LocalTime horaInicio,
                        @Param("horaFin") LocalTime horaFin,
                        @Param("excluirId") Long excluirId);
}
