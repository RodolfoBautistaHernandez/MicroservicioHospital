package com.rodolfo.citas.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rodolfo.citas.dto.CitaRequest;
import com.rodolfo.citas.dto.CitaResponse;
import com.rodolfo.citas.entities.Cita;
import com.rodolfo.citas.enums.EstadoCita;
import com.rodolfo.citas.mappers.CitaMapper;
import com.rodolfo.citas.repositories.CitaRepository;
import com.rodolfo.commons.clients.MedicoClient;
import com.rodolfo.commons.clients.PacienteClient;
import com.rodolfo.commons.dto.MedicoResponse;
import com.rodolfo.commons.dto.PacienteResponse;
import com.rodolfo.commons.enums.DisponibilidadMedico;
import com.rodolfo.commons.enums.EstadoRegistro;
import com.rodolfo.commons.exceptions.EntidadRelacionadaException;
import com.rodolfo.commons.exceptions.RecursoNoEncontradoException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class CitaServiceImpl implements CitaService {
	
	private final CitaRepository citaRepository;
	
	private final CitaMapper citaMapper;
	
	private final MedicoClient medicoClient;
	
	private final PacienteClient pacienteClient;
	
	//private final List<EstadoCita> ESTADOS_INVALIDOS_MODIFICACION = List.of(EstadoCita.CONFIRMADA, 
	//		EstadoCita.EN_CURSO);
	
	private final List<EstadoCita> ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS = 
			List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);
	
	

	@Override
	@Transactional(readOnly = true)
	public List<CitaResponse> listar() {
		log.info("Listado de todas las citas activas solicitado");
		return citaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(cita ->
				citaMapper.entidadResponse(cita,
						obtenerPacienteSinEstado(cita.getIdPaciente()),
						obtenerMedicoSinEstado(cita.getIdMedico()))
				).toList();
		
		/*return citaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(citaMapper::entidadResponse).toList();*/
		
	}

	@Override
	public CitaResponse obtenerPorId(Long id) {
		Cita cita = obtenerCitaActivoOException(id);
		return citaMapper.entidadResponse(cita, obtenerPacienteSinEstado(cita.getIdPaciente()), 
				obtenerMedicoSinEstado(cita.getIdMedico()));
       // return citaMapper.entidadResponse(obtenerCitaActivoOException (id));
        
	}
	
	 @Override
	 @Transactional(readOnly = true)
	 public void medicoTieneCitasAsignadas(Long idMedico) {
		 log.info("Buscando citas asignadas en estado {} o {} para el médico con id: {}",
				 ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS, idMedico);
		 
		 boolean tieneCitas = citaRepository
				 .existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
						 idMedico, 
						 EstadoRegistro.ACTIVO, 
						 ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS);
		if(tieneCitas)
			throw new EntidadRelacionadaException(
					"No se puede modificar el médico ya tiene citas con estado: " + 
			ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS);
		
	 }

	 @Override
	 @Transactional(readOnly = true)
	 public void pacienteTieneCitasAsignadas(Long idPaciente) {
		 log.info("Buscando citas asignadas en estado {} o {} para el médico con id: {}",
				 ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS, idPaciente);
		 
		 boolean tieneCitas = citaRepository
				 .existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
						 idPaciente, 
						 EstadoRegistro.ACTIVO, 
						 ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS);
		if(tieneCitas)
			throw new EntidadRelacionadaException(
					"No se puede modificar el médico ya tiene citas con estado: " + 
			ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS);
		
	 }
	 
	 @Transactional(readOnly = true)
	 private void validarPacienteSinCitaActiva(Long idPaciente) {

		    boolean tieneCitaActiva = citaRepository
		        .existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
		            idPaciente,
		            EstadoRegistro.ACTIVO,
		            ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS
		        );

		    if (tieneCitaActiva) {
		        throw new EntidadRelacionadaException(
		            "El paciente ya tiene una cita activa"
		        );
		    }
		}
	 

	@Override
	public CitaResponse registrar(CitaRequest request) {
		
		log.info("Registrando nueva cita");
		//Esto valida el id del medico este activo en el microservicio
		MedicoResponse medico = obtenerMedicoActivo(request.idMedico());
		
		validarDisponibilidadMedico(medico);
		
		
		
		PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
		
	//	medicoTieneCitasAsignadas(request.idMedico());
	  //  pacienteTieneCitasAsignadas(request.idPaciente());
		// validarMedicoSinCitaActiva(request.idMedico());
		    validarPacienteTieneRegistrosAsignados(request.idPaciente());
		    validarMedicoTieneRegistrosAsignados(request.idPaciente());
		
		Cita cita = citaRepository.save(citaMapper.requestEntidad(request));
		
		cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
        
        
        log.info("Cita {} registrada exitosamente", cita.getEstadoCita() );
        return citaMapper.entidadResponse(cita, paciente, medico);
	}

	@Override
	public CitaResponse actualizar(CitaRequest request, Long id) {
Cita cita = obtenerCitaActivoOException(id); 
		
		log.info("Actualizando Cita con id: {}", cita.getId());
		
		Long idMedicoAnterior = cita.getIdMedico();
		
		EstadoCita nuevoEstadoCita = request.idEstadoCita() != null ?
				EstadoCita.obtenerEstadoCitaPorCodigo(request.idEstadoCita()) : null;
		
		if (nuevoEstadoCita == EstadoCita.CANCELADA) {
			cita.actualizarEstadoCita(nuevoEstadoCita);
			
			cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
			
			return citaMapper.entidadResponse(cita,
					obtenerPacienteActivo(cita.getIdPaciente()),
					obtenerMedicoActivo(cita.getIdMedico()));
		}
		
		MedicoResponse nuevoMedico = cita.getIdMedico().equals(request.idMedico()) ?
				null : obtenerMedicoActivo(request.idMedico());
		
		PacienteResponse nuevoPaciente = cita.getIdPaciente().equals(request.idPaciente()) ?
				null : obtenerPacienteActivo(request.idPaciente());
		
		if(nuevoMedico != null) {
			validarDisponibilidadMedico(nuevoMedico);
		}
		
		if(nuevoPaciente != null) {
			validarPacienteTieneRegistrosAsignados(request.idPaciente());
		}
		
		cita.actualizar(
				request.idPaciente(),
				request.idMedico(),
				request.fechaCita(),
				request.sintomas());
		
		if (nuevoEstadoCita == EstadoCita.CONFIRMADA) {
			cita.actualizarEstadoCita(nuevoEstadoCita);
		}
		
		if (nuevoMedico != null) {
			
			cambiarDisponibilidadMedico(
					idMedicoAnterior,
					DisponibilidadMedico.DISPONIBLE.getCodigo());
		}
		
		cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
		
		return citaMapper.entidadResponse(
				cita,
				obtenerPacienteActivo(cita.getIdPaciente()),
				obtenerMedicoActivo(cita.getIdMedico()));
	}

	@Override
	public void eliminar(Long id) {
		Cita cita = obtenerCitaActivoOException(id);
		
		
		log.info("Eliminando cita con id: {}", id);
		
		
		cita.eliminar();
		
		if(cita.getEstadoCita() == EstadoCita.PENDIENTE || cita.getEstadoCita() == EstadoCita.CONFIRMADA);
		
		
		log.info("Cita con id {} ha sido marcada como eliminada", id);
		
	}
	
	@Override
	 public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {
		
		Cita cita = obtenerCitaActivoOException(idCita);
		log.info("Actualizando estado de la cita: {}", cita.getId());
		
		EstadoCita estadoCita = EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita);
		cita.actualizarEstadoCita(estadoCita);
		
		cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
		
		log.info("Estado de la cita {} actualizado correctamente", cita.getId());
	 }
	
	/*private List<CitaResponse> estadoCita(EstadoRegistro estados) {
	
       return citaRepository.findByEstadoRegistro(estados)
                .stream()
                .map(citaMapper::entidadResponse)
                .toList();
    }*/
	
	/*private void validarMedicoEstadoPorId(EstadoRegistro estados, Long id) {
        log.info("validando estado por id...");
        if (!citaRepository.existsByIdAndEstadoRegistro(id, estados))
            throw new IllegalArgumentException("El medico no se encuetra activo con el id: " + id);
    }*/
	
	 private Cita obtenerCitaActivoOException(Long id){
		 log.info("Buscando cita activa con id: {}", id);
		 
	        return citaRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(()-> 
	        new RecursoNoEncontradoException("Cita activa no encontrado con el id: {} "+ id));
	        
	        
	    }
	 
	 
	/* private void validarEstadoPorId(Long id, EstadoRegistro estado) {
		    log.info("Validando estado por id...");
		    if (citaRepository.findByIdAndEstadoRegistro(id, estado).isEmpty()) {
		        throw new IllegalArgumentException("La cita no se encuentra activa con el id: " + id);
		    }
		}*/

	 private MedicoResponse obtenerMedicoSinEstado(Long id) {//Consultar medicos
		 log.info("Buscando Médico sin estado con id {} en el servicio remoto....");
		 return medicoClient.obtenerMedicoPorIdSinEstado(id);
	 }
	 
	 private MedicoResponse obtenerMedicoActivo(Long id) {//Consultar medicos activos
		 log.info("Buscando Médico activo con id {} en el servicio remoto....");
		 return medicoClient.obtenerMedicoActivoPorId(id);
	 }
	 
	 private PacienteResponse obtenerPacienteActivo(Long id) {
			log.info("Buscando médico activo con id {} en el servicio remoto...", id);
			return pacienteClient.obtenerPacienteActivoPorId(id);
		}
		
		private PacienteResponse obtenerPacienteSinEstado(Long id) {
			log.info("Buscando médico sin estado con id {} en el servicio remoto...", id);
			return pacienteClient.obtenerPacientePorIdSinEstado(id);
		}

		// valida si el Medico está sin citas activas
		private void cambiarDisponibilidadSegunEstadoCita(Long idMedico, EstadoCita estadoCita) {

			switch (estadoCita) {
			case PENDIENTE, CONFIRMADA -> 
			cambiarDisponibilidadMedico(idMedico, DisponibilidadMedico.NO_DISPONIBLE.getCodigo());
			
			case EN_CURSO ->
			cambiarDisponibilidadMedico(idMedico, DisponibilidadMedico.EN_CONSULTA.getCodigo());
			
			case FINALIZADA, CANCELADA -> {
				cambiarDisponibilidadMedico(idMedico, DisponibilidadMedico.DISPONIBLE.getCodigo());
			}
			
			
			}
			}
		
		private void cambiarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {
			log.info("Actualizando disponibilidad del médico con id {} a {}");
			
			medicoClient.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);

		}
		
		private void validarDisponibilidadMedico(MedicoResponse medico) {
			log.info("Validar si un medico tiene una cita activa");
			
		    if (!DisponibilidadMedico.DISPONIBLE.getDescripcion().equalsIgnoreCase(medico.disponibilidad())) 
		        throw new IllegalStateException("El médico no se encuentra en estado" + DisponibilidadMedico.DISPONIBLE);
		    
		}
		
		private void validarPacienteTieneRegistrosAsignados(Long IdPaciente) {
			log.info("Validando si el paciente tiene una cita activa con los estados: {}", ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS);
			
			if( citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
					IdPaciente, EstadoRegistro.ACTIVO, ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS))
				
				throw new EntidadRelacionadaException(
						"No se puede regitrar la cita ya que el paciente solo puede tener una cita activa con los estados: "
								+ ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS);
		}
		
		private void validarMedicoTieneRegistrosAsignados(Long id) {
			if(citaRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(id,
			            EstadoRegistro.ACTIVO, ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS));
			
		}
		
		
	

}
