package com.brasaschicken.model;

/**
 * Modelo de dominio Categoria (capa Model de MVC).
 */
public class Categoria {

    private Integer idCategoria;
    private String nombre;
    private Boolean estado;

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}
