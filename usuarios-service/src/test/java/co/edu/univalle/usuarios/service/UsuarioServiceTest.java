package co.edu.univalle.usuarios.service;

import co.edu.univalle.usuarios.dto.LoginRequest;
import co.edu.univalle.usuarios.dto.UsuarioCreateRequest;
import co.edu.univalle.usuarios.dto.UsuarioResponse;
import co.edu.univalle.usuarios.dto.UsuarioUpdateRequest;
import co.edu.univalle.usuarios.entity.Rol;
import co.edu.univalle.usuarios.entity.Usuario;
import co.edu.univalle.usuarios.exception.ConflictoException;
import co.edu.univalle.usuarios.exception.CredencialesInvalidasException;
import co.edu.univalle.usuarios.exception.RecursoNoEncontradoException;
import co.edu.univalle.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repository, encoder);
    }

    private Usuario existente(Long id, String email, String passwordPlano) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre("Ana");
        u.setEmail(email);
        u.setPassword(encoder.encode(passwordPlano));
        u.setRol(Rol.CLIENTE);
        return u;
    }

    @Test
    void crear_cifraPassword() {
        when(repository.existsByEmail("ana@mail.com")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        service.crear(new UsuarioCreateRequest("Ana", "ana@mail.com", null, "secreto1", Rol.CLIENTE));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());
        String guardado = captor.getValue().getPassword();
        assertThat(guardado).isNotEqualTo("secreto1");
        assertThat(encoder.matches("secreto1", guardado)).isTrue();
    }

    @Test
    void crear_normalizaEmail() {
        when(repository.existsByEmail("ana@mail.com")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        UsuarioResponse r = service.crear(
                new UsuarioCreateRequest("Ana", "  Ana@Mail.com ", null, "secreto1", Rol.CLIENTE));

        assertThat(r.email()).isEqualTo("ana@mail.com");
    }

    @Test
    void crear_emailDuplicado_lanzaConflicto() {
        when(repository.existsByEmail("ana@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(
                new UsuarioCreateRequest("Ana", "ana@mail.com", null, "secreto1", Rol.CLIENTE)))
                .isInstanceOf(ConflictoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void actualizar_sinPassword_conservaAnterior() {
        Usuario ana = existente(1L, "ana@mail.com", "original1");
        String hashAnterior = ana.getPassword();
        when(repository.findById(1L)).thenReturn(Optional.of(ana));
        when(repository.existsByEmailAndIdNot("ana@mail.com", 1L)).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        service.actualizar(1L, new UsuarioUpdateRequest("Ana María", "ana@mail.com", null, null, Rol.CLIENTE));

        assertThat(ana.getPassword()).isEqualTo(hashAnterior);
        assertThat(ana.getNombre()).isEqualTo("Ana María");
    }

    @Test
    void actualizar_emailDeOtro_lanzaConflicto() {
        when(repository.findById(2L)).thenReturn(Optional.of(existente(2L, "luis@mail.com", "clave123")));
        when(repository.existsByEmailAndIdNot("ana@mail.com", 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.actualizar(2L,
                new UsuarioUpdateRequest("Luis", "ana@mail.com", null, null, Rol.CLIENTE)))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void obtener_inexistente_lanzaNoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void login_passwordIncorrecto_lanzaCredencialesInvalidas() {
        when(repository.findByEmail("ana@mail.com"))
                .thenReturn(Optional.of(existente(1L, "ana@mail.com", "correcta1")));

        assertThatThrownBy(() -> service.login(new LoginRequest("ana@mail.com", "incorrecta")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void login_correcto_devuelveUsuario() {
        when(repository.findByEmail("ana@mail.com"))
                .thenReturn(Optional.of(existente(1L, "ana@mail.com", "correcta1")));

        UsuarioResponse r = service.login(new LoginRequest(" ANA@mail.com", "correcta1"));

        assertThat(r.id()).isEqualTo(1L);
        assertThat(r.email()).isEqualTo("ana@mail.com");
    }
}
