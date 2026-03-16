package com.senati.misfinanzas;

public class Gasto {

    private String id;
    private String categoriaId;
    private double monto;
    private String descripcion;
    private String fecha;

    public Gasto() {}

    public Gasto(String id, String categoriaId, double monto, String descripcion, String fecha) {
        this.id = id;
        this.categoriaId = categoriaId;
        this.monto = monto;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCategoriaId() { return categoriaId; }
    public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }

    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}