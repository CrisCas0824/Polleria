package com.brasaschicken.model;

import java.time.LocalDateTime;

public class Pedido {
    private Integer idPedido;
    private Integer idOperacion;
    private String estadoPedido;
    private LocalDateTime fechaCreacion;
    private Boolean servidoEnMesa;
    private Boolean notificadoCocina;
    private String motivoAnulacion;
    private LocalDateTime fechaAnulacion;
    private Integer idEmpleadoAnulacion;

    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }
    public Integer getIdOperacion() { return idOperacion; }
    public void setIdOperacion(Integer idOperacion) { this.idOperacion = idOperacion; }
    public String getEstadoPedido() { return estadoPedido; }
    public void setEstadoPedido(String estadoPedido) { this.estadoPedido = estadoPedido; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public Boolean getServidoEnMesa() { return servidoEnMesa; }
    public void setServidoEnMesa(Boolean servidoEnMesa) { this.servidoEnMesa = servidoEnMesa; }
    public Boolean getNotificadoCocina() { return notificadoCocina; }
    public void setNotificadoCocina(Boolean notificadoCocina) { this.notificadoCocina = notificadoCocina; }
    public String getMotivoAnulacion() { return motivoAnulacion; }
    public void setMotivoAnulacion(String motivoAnulacion) { this.motivoAnulacion = motivoAnulacion; }
    public LocalDateTime getFechaAnulacion() { return fechaAnulacion; }
    public void setFechaAnulacion(LocalDateTime fechaAnulacion) { this.fechaAnulacion = fechaAnulacion; }
    public Integer getIdEmpleadoAnulacion() { return idEmpleadoAnulacion; }
    public void setIdEmpleadoAnulacion(Integer idEmpleadoAnulacion) { this.idEmpleadoAnulacion = idEmpleadoAnulacion; }
}
