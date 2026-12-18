package pe.brasaschicken.entidades;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "empleado")
public class Empleado implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEmpleado")
    private Integer idEmpleado;

    /** Relacion JPA con Persona (@ManyToOne, Sesion 11). */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idPersona")
    private Persona persona;

    @Column(name = "idSede")
    private Integer idSede;

    @Column(name = "turno")
    private String turno;

    @Transient
    private String codigoRol;

    public Empleado() {}

    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer v) { idEmpleado = v; }
    public Persona getPersona() { return persona; }
    public void setPersona(Persona v) { persona = v; }
    public Integer getIdSede() { return idSede; }
    public void setIdSede(Integer v) { idSede = v; }
    public String getTurno() { return turno; }
    public void setTurno(String v) { turno = v; }
    public String getCodigoRol() { return codigoRol; }
    public void setCodigoRol(String v) { codigoRol = v; }
}
