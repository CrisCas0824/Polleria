package pe.brasaschicken.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Entity
@Table(name = "sesion_caja")
public class SesionCaja implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idSesionCaja")
    private Integer idSesionCaja;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idSede")
    private Sede sede;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idCajero")
    private Empleado cajero;

    @Column(name = "abierta")
    private Boolean abierta;

    @Column(name = "fondoInicial", precision = 10, scale = 2)
    private BigDecimal fondoInicial;

    @Column(name = "fechaApertura")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaApertura;

    @Column(name = "fechaCierre")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCierre;

    @Column(name = "efectivoEsperado", precision = 10, scale = 2)
    private BigDecimal efectivoEsperado;

    @Column(name = "efectivoContado", precision = 10, scale = 2)
    private BigDecimal efectivoContado;

    public SesionCaja() {}

    public Integer getIdSesionCaja() { return idSesionCaja; }
    public void setIdSesionCaja(Integer v) { idSesionCaja = v; }
    public Sede getSede() { return sede; }
    public void setSede(Sede v) { sede = v; }
    public Empleado getCajero() { return cajero; }
    public void setCajero(Empleado v) { cajero = v; }
    public Boolean getAbierta() { return abierta; }
    public void setAbierta(Boolean v) { abierta = v; }
    public BigDecimal getFondoInicial() { return fondoInicial; }
    public void setFondoInicial(BigDecimal v) { fondoInicial = v; }
    public Date getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(Date v) { fechaApertura = v; }
    public Date getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(Date v) { fechaCierre = v; }
    public BigDecimal getEfectivoEsperado() { return efectivoEsperado; }
    public void setEfectivoEsperado(BigDecimal v) { efectivoEsperado = v; }
    public BigDecimal getEfectivoContado() { return efectivoContado; }
    public void setEfectivoContado(BigDecimal v) { efectivoContado = v; }
}
