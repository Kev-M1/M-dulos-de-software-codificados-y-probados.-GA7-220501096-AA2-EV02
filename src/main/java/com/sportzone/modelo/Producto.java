package com.sportzone.modelo;

import java.math.BigDecimal;

/** Producto del catálogo de la tienda (tabla {@code productos}). */
public class Producto {

    private int idProducto;
    private int idCategoria;
    /** Solo lectura: se llena al consultar (JOIN con categorias). */
    private String nombreCategoria;
    private String nombre;
    private String descripcion;
    private String marca;
    private BigDecimal precio;
    private int stock;
    private String imagenUrl;
    private boolean activo;

    public Producto() {
        this.activo = true;
    }

    /** Constructor para un producto nuevo (aún sin identificador asignado). */
    public Producto(int idCategoria, String nombre, String descripcion, String marca,
                    BigDecimal precio, int stock, String imagenUrl, boolean activo) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.marca = marca;
        this.precio = precio;
        this.stock = stock;
        this.imagenUrl = imagenUrl;
        this.activo = activo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Producto{id=" + idProducto + ", nombre='" + nombre + "', marca='" + marca
                + "', precio=" + precio + ", stock=" + stock + ", activo=" + activo + '}';
    }
}
