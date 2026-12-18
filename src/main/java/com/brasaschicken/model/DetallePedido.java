package com.brasaschicken.model;

import java.math.BigDecimal;

public class DetallePedido {
    private Integer idDetallePedido;
    private Integer idPedido;
    private Integer idProducto;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private String notaCocina;
    private String cremasSeleccionadas;

    public Integer getIdDetallePedido() { return idDetallePedido; }
    public void setIdDetallePedido(Integer idDetallePedido) { this.idDetallePedido = idDetallePedido; }
    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }
    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public String getNotaCocina() { return notaCocina; }
    public void setNotaCocina(String notaCocina) { this.notaCocina = notaCocina; }
    public String getCremasSeleccionadas() { return cremasSeleccionadas; }
    public void setCremasSeleccionadas(String cremasSeleccionadas) { this.cremasSeleccionadas = cremasSeleccionadas; }
}
