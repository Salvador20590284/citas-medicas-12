package com.salvador.paciente.service;

import com.salvador.commons.dto.pacientes.PacienteRequest;
import com.salvador.commons.dto.pacientes.PacienteResponse;
import com.salvador.commons.service.CrudService;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse> {

    PacienteResponse obtenerPacientePorIdSinEstado(Long id);
}
