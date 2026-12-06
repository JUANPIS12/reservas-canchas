package co.edu.univalle.usuarios.repository;

import co.edu.univalle.usuarios.entity.Rol;
import co.edu.univalle.usuarios.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository repository;

    private Usuario nuevo(String email) {
        Usuario u = new Usuario();
        u.setNombre("Ana Pérez");
        u.setEmail(email);
        u.setTelefono("3001234567");
        u.setPassword("hash");
        u.setRol(Rol.CLIENTE);
        return u;
    }

    @Test
    void guardar_asignaCreadoEn() {
        Usuario guardado = repository.save(nuevo("ana@mail.com"));

        assertThat(guardado.getId()).isNotNull();
        assertThat(guardado.getCreadoEn()).isNotNull();
    }

    @Test
    void findByEmail_encuentraUsuario() {
        repository.save(nuevo("ana@mail.com"));

        assertThat(repository.findByEmail("ana@mail.com")).isPresent();
        assertThat(repository.findByEmail("otro@mail.com")).isEmpty();
    }

    @Test
    void existsByEmailAndIdNot_detectaOtroUsuario() {
        Usuario ana = repository.save(nuevo("ana@mail.com"));
        Usuario luis = repository.save(nuevo("luis@mail.com"));

        // Luis intenta usar el email de Ana -> existe en otro usuario
        assertThat(repository.existsByEmailAndIdNot("ana@mail.com", luis.getId())).isTrue();
        // Ana conserva su propio email -> no cuenta como duplicado
        assertThat(repository.existsByEmailAndIdNot("ana@mail.com", ana.getId())).isFalse();
    }
}
