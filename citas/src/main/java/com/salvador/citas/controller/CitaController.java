
package com.salvador.citas.controller;

import com.salvador.citas.dto.CitaRequest;
import com.salvador.citas.dto.CitaResponse;
import com.salvador.citas.service.CitaService;
import com.salvador.commons.controller.CrudController;
import com.salvador.commons.docs.ProblemaDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "API Citas", description = "Métodos para la gestión de citas")
public class CitaController extends CrudController<CitaRequest, CitaResponse, CitaService> {

    public CitaController(CitaService service) {
        super(service);
    }

    @Operation(
            summary = "Actualizar estado de la cita",
            description = "Actualiza el estado de una cita utilizando " +
                    "el identificador de la cita y el identificador del nuevo estado."
    )
    @ApiResponse(responseCode = "204", description = "Estado de la cita actualizado")
    @ApiResponse(responseCode = "409", description = "El estado de la cita no puede " +
            "actualizarse por regla de negocio",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @PatchMapping("/{idCita}/estado/{idEstado}")
    public ResponseEntity<Void> actualizarEstadoCita(
            @PathVariable @Positive(message = "El idCita debe ser positivo") Long idCita,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado) {

        service.actualizarEstadoCita(idCita, idEstado);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paciente/{id}/citas-bloqueantes")
    @Operation(summary = "Verificar si el paciente tiene citas bloqueantes")
    public ResponseEntity<Boolean> pacienteTieneCitasBloqueantes(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id) {

        return ResponseEntity.ok(
                service.pacienteTieneCitasBloqueantes(id));
    }

    @GetMapping("/medico/{id}/citas-bloqueantes")
    @Operation(summary = "Verificar si el médico tiene citas bloqueantes")
    public ResponseEntity<Boolean> medicoTieneCitasBloqueantes(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id) {

        return ResponseEntity.ok(
                service.medicoTieneCitasBloqueantes(id));
    }

    @GetMapping("/medico/{id}/citas-activas")
    @Operation(summary = "Verificar si el médico tiene citas activas")
    public ResponseEntity<Boolean> medicoTieneCitasActivas(
            @PathVariable("id")
            @Positive(message = "El ID debe ser positivo") Long id) {

        return ResponseEntity.ok(
                service.medicoTieneCitasActivas(id));
    }
}
