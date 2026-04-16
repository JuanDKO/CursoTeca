package clases;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Clientes")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String nombre;

    private String NIF;

    @OneToMany(mappedBy = "clientePadre", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Alumno> alumnos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_pedido_id")
    private Curso cursoPedido;
}
