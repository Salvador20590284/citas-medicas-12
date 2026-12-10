
package com.salvador.citas.entity;

import com.salvador.citas.enums.EstadoCita;
import com.salvador.commons.enums.EstadoRegistro;
import com.salvador.commons.exceptions.ConflictoException;
import com.salvador.commons.exceptions.DatoInvalidoException;
import com.salvador.commons.utils.StringCustomUtils;
import com.salvador.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "CITAS")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Getter
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CITA")
    private Long id;

    @Column(name = "ID_PACIENTE", nullable = false)
    private Long idPaciente;

    @Column(name = "ID_MEDICO", nullable = false)
    private Long idMedico;

    @Column(name = "FECHA_CITA", nullable = false)
    private LocalDateTime fechaCita;

    @Column(name = "SINTOMAS", nullable = false, length = 500)
    private String sintomas;

    @Column(name = "ESTADO_CITA", nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoCita estadoCita;

    @Column(name = "ESTADO_REGISTRO", nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoRegistro estadoRegistro;

    private void validarNoEliminada() {
        if (this.estadoRegistro == EstadoRegistro.ELIMINADO)
            throw new ConflictoException("La cita ya está eliminada");
    }

    private static void validarId(Long id, String campo) {

        String mensaje = "El id del " + campo +
                " es requerido y debe ser positivo";

        ValoresNumericosUtils.validarLongPositivo(id, mensaje);

        if (id == 0)
            throw new DatoInvalidoException(mensaje);
    }

    private static void validarFecha(LocalDateTime fechaCita) {

        if (fechaCita == null ||
                fechaCita.isBefore(LocalDateTime.now()
                        .truncatedTo(ChronoUnit.MINUTES)))
            throw new DatoInvalidoException(
                    "La fecha de la cita es requerida y debe ser presente o futura");
    }

    public static void validarDatos(
            Long idPaciente, Long idMedico,
            LocalDateTime fechaCita, String sintomas) {

        validarId(idPaciente, "paciente");
        validarId(idMedico, "médico");
        validarFecha(fechaCita);

        StringCustomUtils.validarTamanio(
                sintomas == null ? null : sintomas.trim(),
                20, 500,
                "Los síntomas son requeridos y deben contener entre 20 y 500 caracteres");
    }

    private void validarEliminacionPermitida() {

        validarNoEliminada();

        if (!estadoCita.isEliminable())
            throw new ConflictoException(
                    "La cita con estado " + estadoCita +
                            " no puede eliminarse");
    }

    private void validarActualizacionPermitida() {

        validarNoEliminada();

        if (!estadoCita.isActualizable())
            throw new ConflictoException(
                    "La cita con estado " + estadoCita +
                            " no puede actualizarse");
    }

    public void actualizar(
            Long idPaciente, Long idMedico,
            LocalDateTime fechaCita, String sintomas) {

        validarActualizacionPermitida();

        validarDatos(idPaciente, idMedico, fechaCita, sintomas);

        this.idPaciente = idPaciente;
        this.idMedico = idMedico;
        this.fechaCita = fechaCita;
        this.sintomas = sintomas.trim();
    }

    public void actualizarEstadoCita(EstadoCita nuevoEstado) {

        validarNoEliminada();

        if (nuevoEstado == null)
            throw new DatoInvalidoException(
                    "El nuevo estado de la cita es requerido");

        if (!estadoCita.puedeCambiarA(nuevoEstado))
            throw new ConflictoException(
                    "La cita con estado " + estadoCita +
                            " solo puede cambiar a " +
                            estadoCita.puedeCambiar());

        this.estadoCita = nuevoEstado;
    }

    public void eliminar() {

        validarEliminacionPermitida();

        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    public static Cita crear(
            Long idPaciente, Long idMedico,
            LocalDateTime fechaCita, String sintomas) {

        validarDatos(idPaciente, idMedico, fechaCita, sintomas);

        return Cita.builder()
                .idPaciente(idPaciente)
                .idMedico(idMedico)
                .fechaCita(fechaCita)
                .sintomas(sintomas.trim())
                .estadoCita(EstadoCita.PENDIENTE)
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }
}
