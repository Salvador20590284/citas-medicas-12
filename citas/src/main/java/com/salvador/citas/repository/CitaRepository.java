
package com.salvador.citas.repository;

import com.salvador.citas.entity.Cita;
import com.salvador.citas.enums.EstadoCita;
import com.salvador.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findAllByEstadoRegistro(
            EstadoRegistro estadoRegistro);

    Optional<Cita> findByIdAndEstadoRegistro(
            Long id, EstadoRegistro estadoRegistro);

    boolean existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
            Long idPaciente,
            List<EstadoCita> estados,
            EstadoRegistro estadoRegistro);

    boolean existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
            Long idMedico,
            List<EstadoCita> estados,
            EstadoRegistro estadoRegistro);
}
