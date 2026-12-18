package pe.brasaschicken.entidades;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "persona")
public class Persona implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPersona")
    private Integer idPersona;

    @Column(name = "nombre", length = 100)
    private String nombre;

    @Column(name = "apellido", length = 100)
    private String apellido;

    @Column(name = "correo", length = 150)
    private String correo;

    /** Relacion JPA con Rol (@ManyToOne). */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idRol")
    private Rol rol;

    public Persona() {}

    public Integer getIdPersona() { return idPersona; }
    public void setIdPersona(Integer v) { idPersona = v; }
    public String getNombre() { return nombre; }
    public void setNombre(String v) { nombre = v; }
    public String getApellido() { return apellido; }
    public void setApellido(String v) { apellido = v; }
    public String getCorreo() { return correo; }
    public void setCorreo(String v) { correo = v; }
    public Rol getRol() { return rol; }
    public void setRol(Rol v) { rol = v; }

    public String getNombreCompleto() {
        return (nombre == null ? "" : nombre) + " " + (apellido == null ? "" : apellido);
    }
}
