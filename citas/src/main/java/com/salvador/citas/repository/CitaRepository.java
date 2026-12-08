package com.salvador.citas.repository;

import com.salvador.citas.entity.Cita;
import com.salvador.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);
}