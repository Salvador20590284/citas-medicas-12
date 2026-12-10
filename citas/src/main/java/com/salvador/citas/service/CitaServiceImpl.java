
package com.salvador.citas.service;

import com.salvador.citas.dto.CitaRequest;
import com.salvador.citas.dto.CitaResponse;
import com.salvador.citas.entity.Cita;
import com.salvador.citas.enums.EstadoCita;
import com.salvador.citas.mapper.CitaMapper;
import com.salvador.citas.repository.CitaRepository;
import com.salvador.commons.clients.MedicoClient;
import com.salvador.commons.clients.PacienteClient;
import com.salvador.commons.dto.medicos.MedicoResponse;
import com.salvador.commons.dto.pacientes.PacienteResponse;
import com.salvador.commons.enums.DisponibilidadMedico;
import com.salvador.commons.enums.EstadoRegistro;
import com.salvador.commons.exceptions.ConflictoException;
import com.salvador.commons.exceptions.RecursoNoEncontradoException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;
    private final MedicoClient medicoClient;
    private final PacienteClient pacienteClient;

    private static final List<EstadoCita> ESTADOS_ACTIVOS = List.of(
            EstadoCita.PENDIENTE,
            EstadoCita.CONFIRMADA,
            EstadoCita.EN_CURSO
    );

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {

        log.info("Listando todas las citas activas");

        return citaRepository.findAllByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(cita -> citaMapper.entidadAResponse(
                        cita,
                        obtenerPacienteSinEstado(cita.getIdPaciente()),
                        obtenerMedicoSinEstado(cita.getIdMedico())
                )).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(Long id) {

        Cita cita = obtenerCitaOException(id);

        return citaMapper.entidadAResponse(
                cita,
                obtenerPacienteSinEstado(cita.getIdPaciente()),
                obtenerMedicoSinEstado(cita.getIdMedico()));
    }

    @Override
    public CitaResponse registrar(CitaRequest request) {

        log.info("Registrando nueva cita...");

        Cita cita = citaMapper.requestAEntidad(request);

        PacienteResponse paciente =
                obtenerPacienteActivo(request.idPaciente());

        validarPacienteSinCitasActivas(paciente.id());

        MedicoResponse medico =
                obtenerMedicoActivo(request.idMedico());

        validarMedicoActivoDisponible(medico);

        citaRepository.saveAndFlush(cita);

        cambiarDisponibilidadMedicosSegunEstadoCita(
                medico.id(), cita.getEstadoCita());

        log.info("Cita registrada con id: {}", cita.getId());

        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    public CitaResponse actualizar(CitaRequest request, Long id) {

        Cita cita = obtenerCitaOException(id);

        if (!cita.getEstadoCita().isActualizable())
            throw new ConflictoException(
                    "La cita con estado " + cita.getEstadoCita()
                            + " no puede actualizarse");

        Long idMedicoAnterior = cita.getIdMedico();

        boolean cambioMedico =
                !idMedicoAnterior.equals(request.idMedico());

        boolean cambioPaciente =
                !cita.getIdPaciente().equals(request.idPaciente());

        PacienteResponse paciente;

        if (cambioPaciente) {

            paciente = obtenerPacienteActivo(request.idPaciente());

            validarPacienteSinCitasActivas(paciente.id());

        } else {

            paciente = obtenerPacienteSinEstado(request.idPaciente());
        }

        MedicoResponse medico;

        if (cambioMedico) {

            medico = obtenerMedicoActivo(request.idMedico());

            validarMedicoActivoDisponible(medico);

        } else {

            medico = obtenerMedicoSinEstado(request.idMedico());
        }

        log.info("Actualizando cita con id: {}", id);

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas());

        citaRepository.saveAndFlush(cita);

        if (cambioMedico) {

            cambiarDisponibilidadMedicosSegunEstadoCita(
                    medico.id(), cita.getEstadoCita());

            liberarMedicoSiNoTieneCitasActivas(idMedicoAnterior);
        }

        log.info("Cita con id {} actualizada", id);

        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {

        Cita cita = obtenerCitaOException(idCita);

        log.info("Actualizando estado de la cita con id: {}", idCita);

        EstadoCita nuevoEstado =
                EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita);

        cita.actualizarEstadoCita(nuevoEstado);

        if (nuevoEstado == EstadoCita.CONFIRMADA) {
            obtenerPacienteActivo(cita.getIdPaciente());
            obtenerMedicoActivo(cita.getIdMedico());
        }

        citaRepository.saveAndFlush(cita);

        cambiarDisponibilidadMedicosSegunEstadoCita(
                cita.getIdMedico(), cita.getEstadoCita());

        log.info("Estado de la cita con id {} actualizado", idCita);
    }

    @Override
    public void eliminar(Long id) {

        Cita cita = obtenerCitaOException(id);

        log.info("Eliminando cita con id: {}", id);

        cita.eliminar();

        citaRepository.saveAndFlush(cita);

        if (cita.getEstadoCita() == EstadoCita.PENDIENTE)
            liberarMedicoSiNoTieneCitasActivas(cita.getIdMedico());

        log.info("Cita con id {} marcada como eliminada", id);
    }

    private Cita obtenerCitaOException(Long id) {

        log.info("Buscando cita activa con id: {}", id);

        return citaRepository.findByIdAndEstadoRegistro(
                        id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cita activa no encontrada con id: " + id));
    }

    private PacienteResponse obtenerPacienteActivo(Long id) {

        log.info("Buscando paciente activo con id: {}", id);

        try {
            return pacienteClient.obtenerPacienteActivoPorId(id);

        } catch (FeignException.NotFound e) {

            throw new RecursoNoEncontradoException(
                    "Paciente activo no encontrado con id: " + id);
        }
    }

    private PacienteResponse obtenerPacienteSinEstado(Long id) {

        log.info("Buscando paciente sin estado con id: {}", id);

        try {
            return pacienteClient.obtenerPacienteSinEstadoPorId(id);

        } catch (FeignException.NotFound e) {

            throw new RecursoNoEncontradoException(
                    "Paciente no encontrado con id: " + id);
        }
    }

    private MedicoResponse obtenerMedicoActivo(Long id) {

        log.info("Buscando médico activo con id: {}", id);

        try {
            return medicoClient.obtenerMedicosActivoPorId(id);

        } catch (FeignException.NotFound e) {

            throw new RecursoNoEncontradoException(
                    "Médico activo no encontrado con id: " + id);
        }
    }

    private MedicoResponse obtenerMedicoSinEstado(Long id) {

        log.info("Buscando médico sin estado con id: {}", id);

        try {
            return medicoClient.obtenerMedicosSinEstadoPorId(id);

        } catch (FeignException.NotFound e) {

            throw new RecursoNoEncontradoException(
                    "Médico no encontrado con id: " + id);
        }
    }

    private void validarPacienteSinCitasActivas(Long idPaciente) {

        log.info("Validando citas activas del paciente: {}", idPaciente);

        if (citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
                idPaciente, ESTADOS_ACTIVOS, EstadoRegistro.ACTIVO))

            throw new ConflictoException(
                    "El paciente ya tiene una cita activa");
    }

    private void validarMedicoActivoDisponible(MedicoResponse medico) {

        log.info("Validando disponibilidad del médico...");

        if (!DisponibilidadMedico.DISPONIBLE.getCodigo()
                .equals(medico.idDisponibilidad()))

            throw new ConflictoException(
                    "El médico activo no está disponible para consulta");

        if (citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
                medico.id(), ESTADOS_ACTIVOS, EstadoRegistro.ACTIVO))

            throw new ConflictoException(
                    "El médico ya tiene una cita activa");
    }

    private void actualizarDisponibilidadMedico(
            Long idMedico, Long idDisponibilidad) {

        log.info("Actualizando disponibilidad del médico: {}", idMedico);

        try {

            medicoClient.actualizarDisponibilidadMedico(
                    idMedico, idDisponibilidad);

        } catch (FeignException.NotFound e) {

            throw new RecursoNoEncontradoException(
                    "Médico activo no encontrado con id: " + idMedico);
        }
    }

    private void liberarMedicoSiNoTieneCitasActivas(Long idMedico) {

        boolean tieneCitasActivas =
                citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
                        idMedico, ESTADOS_ACTIVOS, EstadoRegistro.ACTIVO);

        if (!tieneCitasActivas) {

            try {
                obtenerMedicoActivo(idMedico);

            } catch (RecursoNoEncontradoException e) {

                obtenerMedicoSinEstado(idMedico);

                log.info("El médico {} está eliminado", idMedico);

                return;
            }

            actualizarDisponibilidadMedico(
                    idMedico,
                    DisponibilidadMedico.DISPONIBLE.getCodigo());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean medicoTieneCitasActivas(Long idMedico) {

        return citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
                idMedico,
                ESTADOS_ACTIVOS,
                EstadoRegistro.ACTIVO);
    }

    private void cambiarDisponibilidadMedicosSegunEstadoCita(
            Long idMedico, EstadoCita estadoCita) {

        switch (estadoCita) {

            case PENDIENTE, CONFIRMADA ->
                    actualizarDisponibilidadMedico(
                            idMedico,
                            DisponibilidadMedico.NO_DISPONIBLE.getCodigo());

            case EN_CURSO ->
                    actualizarDisponibilidadMedico(
                            idMedico,
                            DisponibilidadMedico.EN_CONSULTA.getCodigo());

            case FINALIZADA, CANCELADA ->
                    liberarMedicoSiNoTieneCitasActivas(idMedico);
        }
    }

    private static final List<EstadoCita> ESTADOS_BLOQUEANTES = List.of(
            EstadoCita.CONFIRMADA,
            EstadoCita.EN_CURSO
    );

    @Override
    @Transactional(readOnly = true)
    public boolean pacienteTieneCitasBloqueantes(Long idPaciente) {

        return citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
                idPaciente,
                ESTADOS_BLOQUEANTES,
                EstadoRegistro.ACTIVO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean medicoTieneCitasBloqueantes(Long idMedico) {

        return citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
                idMedico,
                ESTADOS_BLOQUEANTES,
                EstadoRegistro.ACTIVO);
    }


}
