package co.edu.univalle.reservas.repository;

import co.edu.univalle.reservas.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByReservaIdOrderByIdAsc(Long reservaId);

    @Query("select coalesce(sum(p.valor), 0) from Pago p where p.reserva.id = :reservaId")
    BigDecimal totalPagado(@Param("reservaId") Long reservaId);

    @Modifying
    @Query("delete from Pago p where p.reserva.id = :reservaId")
    void eliminarPorReserva(@Param("reservaId") Long reservaId);
}
