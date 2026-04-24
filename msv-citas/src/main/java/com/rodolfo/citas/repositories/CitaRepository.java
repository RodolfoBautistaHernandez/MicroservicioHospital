package com.rodolfo.citas.repositories;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rodolfo.citas.entities.Cita;
import com.rodolfo.citas.enums.EstadoCita;
import com.rodolfo.commons.enums.EstadoRegistro;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long>{
	
	List<Cita>findByEstadoRegistro(EstadoRegistro estadoRegistro);
	
	Optional<Cita> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro );
	
	//boolean existsByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);
	
	
	boolean existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(Long idMedico, EstadoRegistro estadoRegistro,
			 List<EstadoCita> estadosCita);
	
	
	boolean existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(Long idPaciente, EstadoRegistro estadoRegistro,
			 List<EstadoCita> estadosCita);
	


}
