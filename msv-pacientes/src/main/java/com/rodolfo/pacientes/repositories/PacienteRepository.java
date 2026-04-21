package com.rodolfo.pacientes.repositories;

import com.rodolfo.commons.enums.EstadoRegistro;
import com.rodolfo.pacientes.entities.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PacienteRepository  extends JpaRepository<Paciente, Long> {
	
	List<Paciente> findByEstadoRegistro(EstadoRegistro estadoRegistrp);
	
	Optional<Paciente> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);
	
    boolean existsByEmailIgnoreCaseAndEstadoRegistro(
            String email,
            EstadoRegistro estadoRegistrp
    );

    boolean existsByTelefonoIgnoreCaseAndEstadoRegistro(
            String telefono,
            EstadoRegistro estadoRegistrp
    );

    boolean existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
            String email,
            EstadoRegistro estadoRegistrp,
            Long id
    );

    boolean existsByTelefonoIgnoreCaseAndEstadoRegistroAndIdNot(
            String telefono,
            EstadoRegistro estadoRegistrp,
            Long id
    );

    

}
