package com.salvador.medicos.service;

import com.salvador.commons.dto.medicos.MedicoRequest;
import com.salvador.commons.dto.medicos.MedicoResponse;
import com.salvador.commons.service.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {

    MedicoResponse obtenerMedicoPorIdSinEstado(Long id);

    void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);

    void actualizarDisponibilidadAutomatica(Long idMedico, Long idDisponibilidad);
}