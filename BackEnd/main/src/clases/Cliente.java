package clases;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa a un cliente (empresa, institución o particular).
 * Los clientes pueden tener varios alumnos asociados que realizan cursos en la plataforma.
 */
@Entity
@Table(name = "Clientes")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cliente {
    /** Identificador único del cliente. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /** Nombre de la empresa o cliente. */
    private String nombre;

    /** Número de Identificación Fiscal del cliente. */
    private String NIF;

    /** Lista de alumnos que pertenecen o están asociados a este cliente. */
    @OneToMany(mappedBy = "clientePadre", cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JsonIgnore
    private List<Alumno> alumnos;

    /** Curso principal o actual que ha solicitado el cliente (si aplica). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_pedido_id")
    private Curso cursoPedido;
}
