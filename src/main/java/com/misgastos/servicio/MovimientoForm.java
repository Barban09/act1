package com.misgastos.servicio;

import com.misgastos.modelo.Movimiento;
import java.time.LocalDate;

/** Datos del formulario de movimiento, tal como llegan del navegador (texto sin validar). */
public class MovimientoForm {

    private String tipo = "GASTO";
    private String importe = "";
    private String fecha = LocalDate.now().toString();
    private Long categoriaId;
    private String descripcion = "";

    public static MovimientoForm desde(Movimiento m) {
        MovimientoForm f = new MovimientoForm();
        f.tipo = m.getTipo().name();
        f.importe = Importes.paraFormulario(m.getImporteCent());
        f.fecha = m.getFecha().toString();
        f.categoriaId = m.getCategoria().getId();
        f.descripcion = m.getDescripcion();
        return f;
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getImporte() { return importe; }
    public void setImporte(String importe) { this.importe = importe; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
