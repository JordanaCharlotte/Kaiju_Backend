package cl.duoc.msusuarios.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Column(unique = true)
    private String email;

    // Nunca se guarda la contraseña real: solo su hash BCrypt
    private String passwordHash;

    // Se guarda como texto (VARCHAR) para poder agregar roles nuevos sin rehacer la base
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(30)")
    private Rol rol;

    // Recuperación de contraseña: código de 6 dígitos que vence a los 10 minutos.
    // Se guarda solo el hash del código, igual que con la contraseña.
    private String codigoRecuperacionHash;

    private LocalDateTime codigoRecuperacionVence;

    public Usuario() {
    }

    public Usuario(String nombre, String email, String passwordHash, Rol rol) {
        this.nombre = nombre;
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getCodigoRecuperacionHash() { return codigoRecuperacionHash; }
    public void setCodigoRecuperacionHash(String codigoRecuperacionHash) { this.codigoRecuperacionHash = codigoRecuperacionHash; }

    public LocalDateTime getCodigoRecuperacionVence() { return codigoRecuperacionVence; }
    public void setCodigoRecuperacionVence(LocalDateTime codigoRecuperacionVence) { this.codigoRecuperacionVence = codigoRecuperacionVence; }
}
