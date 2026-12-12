package pe.edu.cibertec.stockwebapi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Cada intento de inicio de sesión, correcto o fallido
@Entity
@Table(name = "accesos")
@Getter
@Setter
@NoArgsConstructor
public class Acceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    // Queda vacío cuando el usuario escrito no existe
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private Boolean exitoso;

    @Column(length = 45)
    private String ip;

    @Column(length = 100)
    private String detalle;
}
