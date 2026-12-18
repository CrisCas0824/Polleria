package com.brasaschicken.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OperacionDelivery {
    private Integer idOperacion;
    private Integer idEmpleado;
    private String estadoDelivery;
    private String direccionDestino;
    private String referencia;
    private String telefonoContacto;
    private BigDecimal costoEnvio;
    private LocalDateTime horaSalida;
    private LocalDateTime horaEntrega;
    private Boolean liquidadoEnCaja;

    public Integer getIdOperacion() { return idOperacion; }
    public void setIdOperacion(Integer idOperacion) { this.idOperacion = idOperacion; }
    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }
    public String getEstadoDelivery() { return estadoDelivery; }
    public void setEstadoDelivery(String estadoDelivery) { this.estadoDelivery = estadoDelivery; }
    public String getDireccionDestino() { return direccionDestino; }
    public void setDireccionDestino(String direccionDestino) { this.direccionDestino = direccionDestino; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public String getTelefonoContacto() { return telefonoContacto; }
    public void setTelefonoContacto(String telefonoContacto) { this.telefonoContacto = telefonoContacto; }
    public BigDecimal getCostoEnvio() { return costoEnvio; }
    public void setCostoEnvio(BigDecimal costoEnvio) { this.costoEnvio = costoEnvio; }
    public LocalDateTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalDateTime horaSalida) { this.horaSalida = horaSalida; }
    public LocalDateTime getHoraEntrega() { return horaEntrega; }
    public void setHoraEntrega(LocalDateTime horaEntrega) { this.horaEntrega = horaEntrega; }
    public Boolean getLiquidadoEnCaja() { return liquidadoEnCaja; }
    public void setLiquidadoEnCaja(Boolean liquidadoEnCaja) { this.liquidadoEnCaja = liquidadoEnCaja; }
}
