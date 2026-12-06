package co.edu.univalle.canchas.repository;

import co.edu.univalle.canchas.entity.Cancha;
import co.edu.univalle.canchas.entity.TipoCancha;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CanchaRepositoryTest {

    @Autowired
    private CanchaRepository repository;

    private Cancha nueva(String nombre, boolean activa) {
        Cancha c = new Cancha();
        c.setNombre(nombre);
        c.setTipo(TipoCancha.FUTBOL_5);
        c.setPrecioHora(new BigDecimal("80000.00"));
        c.setActiva(activa);
        return c;
    }

    @Test
    void nueva_quedaActivaPorDefecto() {
        Cancha c = new Cancha();
        c.setNombre("Cancha 1");
        c.setTipo(TipoCancha.VOLEIBOL);
        c.setPrecioHora(new BigDecimal("50000"));

        assertThat(repository.save(c).isActiva()).isTrue();
    }

    @Test
    void findByActiva_filtraInactivas() {
        repository.save(nueva("Cancha 1", true));
        repository.save(nueva("Cancha 2", false));

        assertThat(repository.findByActivaOrderByIdAsc(true))
                .extracting(Cancha::getNombre).containsExactly("Cancha 1");
    }

    @Test
    void existsByNombreIgnoreCase_ignoraMayusculas() {
        repository.save(nueva("Cancha Sintética", true));

        assertThat(repository.existsByNombreIgnoreCase("cancha sintética")).isTrue();
    }

    @Test
    void existsByNombreIgnoreCaseAndIdNot_detectaOtraCancha() {
        Cancha a = repository.save(nueva("Cancha A", true));
        Cancha b = repository.save(nueva("Cancha B", true));

        assertThat(repository.existsByNombreIgnoreCaseAndIdNot("cancha a", b.getId())).isTrue();
        assertThat(repository.existsByNombreIgnoreCaseAndIdNot("cancha a", a.getId())).isFalse();
    }
}
