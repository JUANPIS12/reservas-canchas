package co.edu.univalle.reservas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/**
 * Vista de SOLO LECTURA de la tabla "usuarios".
 * El dueño de esta tabla es usuarios-service; aquí se mapea únicamente
 * para que reservas y pagos tengan llaves foráneas reales (@ManyToOne).
 */
@Entity
@Immutable
@Table(name = "usuarios")
public class Usuario {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String email;

    protected Usuario() {
    }

    public Usuario(Long id, String nombre, String email) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
}
