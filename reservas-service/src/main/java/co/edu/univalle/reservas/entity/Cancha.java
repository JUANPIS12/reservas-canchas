package co.edu.univalle.reservas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/**
 * Vista de SOLO LECTURA de la tabla "canchas".
 * El dueño de esta tabla es canchas-service; aquí se mapea únicamente
 * para la llave foránea reservas.cancha_id. El precio y si está activa
 * se consultan a canchas-service por REST (ver CanchaClient).
 */
@Entity
@Immutable
@Table(name = "canchas")
public class Cancha {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    protected Cancha() {
    }

    public Cancha(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}
