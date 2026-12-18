package com.brasaschicken.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SesionCaja {
    private Integer idSesionCaja;
    private Integer idSede;
    private Integer idCajero;
    private Boolean abierta;
    private BigDecimal fondoInicial;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private BigDecimal efectivoEsperado;
    private BigDecimal efectivoContado;

    public Integer getIdSesionCaja() { return idSesionCaja; }
    public void setIdSesionCaja(Integer idSesionCaja) { this.idSesionCaja = idSesionCaja; }
    public Integer getIdSede() { return idSede; }
    public void setIdSede(Integer idSede) { this.idSede = idSede; }
    public Integer getIdCajero() { return idCajero; }
    public void setIdCajero(Integer idCajero) { this.idCajero = idCajero; }
    public Boolean getAbierta() { return abierta; }
    public void setAbierta(Boolean abierta) { this.abierta = abierta; }
    public BigDecimal getFondoInicial() { return fondoInicial; }
    public void setFondoInicial(BigDecimal fondoInicial) { this.fondoInicial = fondoInicial; }
    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDateTime fechaApertura) { this.fechaApertura = fechaApertura; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(LocalDateTime fechaCierre) { this.fechaCierre = fechaCierre; }
    public BigDecimal getEfectivoEsperado() { return efectivoEsperado; }
    public void setEfectivoEsperado(BigDecimal efectivoEsperado) { this.efectivoEsperado = efectivoEsperado; }
    public BigDecimal getEfectivoContado() { return efectivoContado; }
    public void setEfectivoContado(BigDecimal efectivoContado) { this.efectivoContado = efectivoContado; }
}
