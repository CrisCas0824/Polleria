package pe.brasaschicken.dto;

/** Repartidor disponible por sede (para el combo de asignacion). */
public class RepartidorDTO {
    private Integer idEmpleado;
    private String nombreCompleto;
    private Integer idSede;
    private String sede;
    private String turno;

    public RepartidorDTO() {}

    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer v) { idEmpleado = v; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String v) { nombreCompleto = v; }
    public Integer getIdSede() { return idSede; }
    public void setIdSede(Integer v) { idSede = v; }
    public String getSede() { return sede; }
    public void setSede(String v) { sede = v; }
    public String getTurno() { return turno; }
    public void setTurno(String v) { turno = v; }
}
