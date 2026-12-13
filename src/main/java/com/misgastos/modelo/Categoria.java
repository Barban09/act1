package com.misgastos.modelo;

import jakarta.persistence.*;

/** Categoría de gasto o de ingreso. Las de gasto pueden tener un presupuesto mensual. */
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    /** Presupuesto mensual en céntimos; null si no hay límite. */
    private Long presupuestoCent;

    protected Categoria() {
    }

    public Categoria(String nombre, Tipo tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Tipo getTipo() { return tipo; }
    public Long getPresupuestoCent() { return presupuestoCent; }
    public void setPresupuestoCent(Long presupuestoCent) { this.presupuestoCent = presupuestoCent; }
}
