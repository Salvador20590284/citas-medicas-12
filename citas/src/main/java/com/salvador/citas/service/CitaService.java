package com.salvador.citas.service;

import com.salvador.citas.dto.CitaRequest;
import com.salvador.citas.dto.CitaResponse;
import com.salvador.commons.service.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse> {

    void actualizarEstadoCita(Long idCita, Long idEstadoCita);

    boolean pacienteTieneCitasBloqueantes(Long idPaciente);

    boolean medicoTieneCitasBloqueantes(Long idMedico);

    boolean medicoTieneCitasActivas(Long idMedico);
}