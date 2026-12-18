package pe.brasaschicken.entidades;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "rol")
public class Rol implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idRol")
    private Integer idRol;

    @Column(name = "codigo", length = 20)
    private String codigo;

    @Column(name = "nombre", length = 50)
    private String nombre;

    public Rol() {}

    public Integer getIdRol() { return idRol; }
    public void setIdRol(Integer v) { idRol = v; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String v) { codigo = v; }
    public String getNombre() { return nombre; }
    public void setNombre(String v) { nombre = v; }
}
