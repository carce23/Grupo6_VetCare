package com.veterinaria.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import lombok.Data;

@Data
@Entity
@Table(name = "historial_medico")
public class HistorialMedico implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Long idHistorial;

    private LocalDate fecha;

    @NotBlank
    @Size(max = 255)
    private String diagnostico;

    @NotBlank
    @Size(max = 255)
    private String tratamiento;

    @Size(max = 255)
    private String observaciones;

    @ManyToOne
    @JoinColumn(name = "id_mascota")
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "id_veterinario")
    private Usuario veterinario;
}
