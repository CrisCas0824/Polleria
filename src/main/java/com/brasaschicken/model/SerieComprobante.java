package com.brasaschicken.model;

public class SerieComprobante {
    private Integer idSerie;
    private String tipoComprobante;
    private String serie;
    private Integer ultimoNumero;

    public Integer getIdSerie() { return idSerie; }
    public void setIdSerie(Integer idSerie) { this.idSerie = idSerie; }
    public String getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(String tipoComprobante) { this.tipoComprobante = tipoComprobante; }
    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }
    public Integer getUltimoNumero() { return ultimoNumero; }
    public void setUltimoNumero(Integer ultimoNumero) { this.ultimoNumero = ultimoNumero; }
}
