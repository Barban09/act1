package com.misgastos.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Un gasto o un ingreso. El importe se guarda en céntimos para evitar errores de redondeo. */
@Entity
@Table(name = "movimientos", indexes = @Index(name = "idx_movimientos_fecha", columnList = "fecha"))
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    @Column(nullable = false)
    private long importeCent;

    @Column(nullable = false)
    private LocalDate fecha;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Categoria categoria;

    @Column(nullable = false, length = 200)
    private String descripcion = "";

    protected Movimiento() {
    }

    public Movimiento(Tipo tipo, long importeCent, LocalDate fecha, Categoria categoria, String descripcion) {
        actualizar(tipo, importeCent, fecha, categoria, descripcion);
    }

    public final void actualizar(Tipo tipo, long importeCent, LocalDate fecha, Categoria categoria, String descripcion) {
        this.tipo = tipo;
        this.importeCent = importeCent;
        this.fecha = fecha;
        this.categoria = categoria;
        this.descripcion = descripcion == null ? "" : descripcion;
    }

    public Long getId() { return id; }
    public Tipo getTipo() { return tipo; }
    public long getImporteCent() { return importeCent; }
    public LocalDate getFecha() { return fecha; }
    public Categoria getCategoria() { return categoria; }
    public String getDescripcion() { return descripcion; }

    public boolean isGasto() {
        return tipo == Tipo.GASTO;
    }
}
