package pe.brasaschicken.dto;

import java.math.BigDecimal;
import java.util.Date;

/** Fila de la pantalla de despachos (repartidor). */
public class DeliveryRowDTO {
    private Integer idOperacion;
    private Integer idSede;
    private String sede;
    private String cliente;
    private String direccion;
    private String referencia;
    private String telefono;
    private BigDecimal total;
    private String estadoDelivery;
    private String repartidor;
    private Integer idRepartidor;
    private Date fechaCreacion;

    public DeliveryRowDTO() {}

    public Integer getIdOperacion() { return idOperacion; }
    public void setIdOperacion(Integer v) { idOperacion = v; }
    public Integer getIdSede() { return idSede; }
    public void setIdSede(Integer v) { idSede = v; }
    public String getSede() { return sede; }
    public void setSede(String v) { sede = v; }
    public String getCliente() { return cliente; }
    public void setCliente(String v) { cliente = v; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String v) { direccion = v; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String v) { referencia = v; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { telefono = v; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal v) { total = v; }
    public String getEstadoDelivery() { return estadoDelivery; }
    public void setEstadoDelivery(String v) { estadoDelivery = v; }
    public String getRepartidor() { return repartidor; }
    public void setRepartidor(String v) { repartidor = v; }
    public Integer getIdRepartidor() { return idRepartidor; }
    public void setIdRepartidor(Integer v) { idRepartidor = v; }
    public Date getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Date v) { fechaCreacion = v; }
}
