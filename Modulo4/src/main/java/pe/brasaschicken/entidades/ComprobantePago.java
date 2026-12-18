package pe.brasaschicken.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Entity
@Table(name = "comprobante_pago")
public class ComprobantePago implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idComprobante")
    private Integer idComprobante;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idPago")
    private Pago pago;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoComprobante")
    private TipoComprobante tipoComprobante;

    @Column(name = "serie", length = 4)
    private String serie;

    @Column(name = "numero")
    private Integer numero;

    @Column(name = "docCliente", length = 11)
    private String docCliente;

    @Column(name = "fechaEmision")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaEmision;

    @Column(name = "subtotal", precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "igv", precision = 10, scale = 2)
    private BigDecimal igv;

    @Column(name = "total", precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoComprobante estado;

    public enum EstadoComprobante { EMITIDO, ANULADO }

    public ComprobantePago() {}

    public Integer getIdComprobante() { return idComprobante; }
    public void setIdComprobante(Integer v) { idComprobante = v; }
    public Pago getPago() { return pago; }
    public void setPago(Pago v) { pago = v; }
    public TipoComprobante getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(TipoComprobante v) { tipoComprobante = v; }
    public String getSerie() { return serie; }
    public void setSerie(String v) { serie = v; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer v) { numero = v; }
    public String getDocCliente() { return docCliente; }
    public void setDocCliente(String v) { docCliente = v; }
    public Date getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(Date v) { fechaEmision = v; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal v) { subtotal = v; }
    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal v) { igv = v; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal v) { total = v; }
    public EstadoComprobante getEstado() { return estado; }
    public void setEstado(EstadoComprobante v) { estado = v; }
}
