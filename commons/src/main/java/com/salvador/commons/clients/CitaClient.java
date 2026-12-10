package com.salvador.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "citas")
public interface CitaClient {

    @GetMapping("/paciente/{id}/citas-bloqueantes")
    boolean pacienteTieneCitasBloqueantes(
            @PathVariable("id") Long id);

    @GetMapping("/medico/{id}/citas-bloqueantes")
    boolean medicoTieneCitasBloqueantes(
            @PathVariable("id") Long id);

    @GetMapping("/medico/{id}/citas-activas")
    boolean medicoTieneCitasActivas(
            @PathVariable("id") Long id);
}