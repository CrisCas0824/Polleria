package pe.brasaschicken.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

/**
 * Entidad que mapea la tabla operacion_delivery (logistica de despacho).
 * Estados: SIN_ASIGNAR -> ASIGNADO -> EN_RUTA -> ENTREGADO.
 * Relaciones JPA: @OneToOne con Operacion (PK compartida) y
 * @ManyToOne con Empleado (repartidor asignado).
 */
@Entity
@Table(name = "operacion_delivery")
public class OperacionDelivery implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idOperacion", insertable = false, updatable = false)
    private Operacion operacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idEmpleado")
    private Empleado empleado;

    @Enumerated(EnumType.STRING)
    @Column(name = "estadoDelivery")
    private EstadoDelivery estadoDelivery;

    @Column(name = "direccionDestino", length = 200)
    private String direccionDestino;

    @Column(name = "referencia", length = 200)
    private String referencia;

    @Column(name = "telefonoContacto", length = 20)
    private String telefonoContacto;

    @Column(name = "costoEnvio", precision = 10, scale = 2)
    private BigDecimal costoEnvio;

    @Column(name = "horaSalida")
    @Temporal(TemporalType.TIMESTAMP)
    private Date horaSalida;

    @Column(name = "horaEntrega")
    @Temporal(TemporalType.TIMESTAMP)
    private Date horaEntrega;

    @Column(name = "liquidadoEnCaja")
    private Boolean liquidadoEnCaja;

    public enum EstadoDelivery { SIN_ASIGNAR, ASIGNADO, EN_RUTA, ENTREGADO }

    public OperacionDelivery() {}

    public Integer getIdOperacion() { return idOperacion; }
    public void setIdOperacion(Integer v) { idOperacion = v; }
    public Operacion getOperacion() { return operacion; }
    public void setOperacion(Operacion v) { operacion = v; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado v) { empleado = v; }
    public EstadoDelivery getEstadoDelivery() { return estadoDelivery; }
    public void setEstadoDelivery(EstadoDelivery v) { estadoDelivery = v; }
    public String getDireccionDestino() { return direccionDestino; }
    public void setDireccionDestino(String v) { direccionDestino = v; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String v) { referencia = v; }
    public String getTelefonoContacto() { return telefonoContacto; }
    public void setTelefonoContacto(String v) { telefonoContacto = v; }
    public BigDecimal getCostoEnvio() { return costoEnvio; }
    public void setCostoEnvio(BigDecimal v) { costoEnvio = v; }
    public Date getHoraSalida() { return horaSalida; }
    public void setHoraSalida(Date v) { horaSalida = v; }
    public Date getHoraEntrega() { return horaEntrega; }
    public void setHoraEntrega(Date v) { horaEntrega = v; }
    public Boolean getLiquidadoEnCaja() { return liquidadoEnCaja; }
    public void setLiquidadoEnCaja(Boolean v) { liquidadoEnCaja = v; }
}
