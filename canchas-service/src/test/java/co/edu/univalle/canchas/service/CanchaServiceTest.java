package co.edu.univalle.canchas.service;

import co.edu.univalle.canchas.dto.CanchaRequest;
import co.edu.univalle.canchas.dto.CanchaResponse;
import co.edu.univalle.canchas.entity.Cancha;
import co.edu.univalle.canchas.entity.TipoCancha;
import co.edu.univalle.canchas.exception.ConflictoException;
import co.edu.univalle.canchas.exception.RecursoNoEncontradoException;
import co.edu.univalle.canchas.repository.CanchaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CanchaServiceTest {

    @Mock
    private CanchaRepository repository;

    @InjectMocks
    private CanchaService service;

    private CanchaRequest req(String nombre, Boolean activa) {
        return new CanchaRequest(nombre, TipoCancha.FUTBOL_5, new BigDecimal("80000"), "Grama sintética", activa);
    }

    private Cancha existente(Long id, String nombre) {
        Cancha c = new Cancha();
        c.setId(id);
        c.setNombre(nombre);
        c.setTipo(TipoCancha.MICROFUTBOL);
        c.setPrecioHora(new BigDecimal("60000"));
        return c;
    }

    @Test
    void crear_sinActiva_quedaActiva() {
        when(repository.existsByNombreIgnoreCase("Cancha 1")).thenReturn(false);
        when(repository.save(any(Cancha.class))).thenAnswer(i -> i.getArgument(0));

        CanchaResponse r = service.crear(req("  Cancha 1 ", null));

        assertThat(r.activa()).isTrue();
        assertThat(r.nombre()).isEqualTo("Cancha 1");
    }

    @Test
    void crear_nombreRepetido_lanzaConflicto() {
        when(repository.existsByNombreIgnoreCase("Cancha 1")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(req("Cancha 1", true)))
                .isInstanceOf(ConflictoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void actualizar_cambiaDatos() {
        Cancha c = existente(1L, "Vieja");
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(repository.existsByNombreIgnoreCaseAndIdNot("Nueva", 1L)).thenReturn(false);
        when(repository.save(any(Cancha.class))).thenAnswer(i -> i.getArgument(0));

        CanchaResponse r = service.actualizar(1L, req("Nueva", false));

        assertThat(r.nombre()).isEqualTo("Nueva");
        assertThat(r.tipo()).isEqualTo(TipoCancha.FUTBOL_5);
        assertThat(r.activa()).isFalse();
    }

    @Test
    void actualizar_nombreDeOtra_lanzaConflicto() {
        when(repository.findById(2L)).thenReturn(Optional.of(existente(2L, "B")));
        when(repository.existsByNombreIgnoreCaseAndIdNot("A", 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.actualizar(2L, req("A", true)))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void listar_soloActivas_usaFiltro() {
        when(repository.findByActivaOrderByIdAsc(true)).thenReturn(List.of(existente(1L, "A")));

        assertThat(service.listar(true)).hasSize(1);
    }

    @Test
    void obtener_inexistente_lanzaNoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
