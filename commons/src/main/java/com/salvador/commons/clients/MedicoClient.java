package com.salvador.commons.clients;

import com.salvador.commons.dto.medicos.MedicoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "medicos")
public interface MedicoClient {

    @GetMapping("/{id}")
    MedicoResponse obtenerMedicosActivoPorId(
            @PathVariable("id") Long id);

    @GetMapping("/id-medico/{id}")
    MedicoResponse obtenerMedicosSinEstadoPorId(
            @PathVariable("id") Long id);

    @PutMapping("/interno/{idMedico}/disponibilidad/{idDisponibilidad}")
    void actualizarDisponibilidadMedico(
            @PathVariable("idMedico") Long idMedico,
            @PathVariable("idDisponibilidad") Long idDisponibilidad);
}