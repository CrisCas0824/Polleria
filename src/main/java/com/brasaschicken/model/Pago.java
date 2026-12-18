package com.brasaschicken.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pago {
    private Integer idPago;
    private Integer idOperacion;
    private Integer idSesionCaja;
    private LocalDateTime fecha;
    private String metodoPago;
    private BigDecimal total;
    private BigDecimal montoRecibido;
    private String codigoTransaccion;
    private String estado;

    public Integer getIdPago() { return idPago; }
    public void setIdPago(Integer idPago) { this.idPago = idPago; }
    public Integer getIdOperacion() { return idOperacion; }
    public void setIdOperacion(Integer idOperacion) { this.idOperacion = idOperacion; }
    public Integer getIdSesionCaja() { return idSesionCaja; }
    public void setIdSesionCaja(Integer idSesionCaja) { this.idSesionCaja = idSesionCaja; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getMontoRecibido() { return montoRecibido; }
    public void setMontoRecibido(BigDecimal montoRecibido) { this.montoRecibido = montoRecibido; }
    public String getCodigoTransaccion() { return codigoTransaccion; }
    public void setCodigoTransaccion(String codigoTransaccion) { this.codigoTransaccion = codigoTransaccion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
