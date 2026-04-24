package com.rodolfo.pacientes.services;



import com.rodolfo.commons.clients.CitaClient;
import com.rodolfo.commons.clients.PacienteClient;
import com.rodolfo.commons.dto.PacienteRequest;
import com.rodolfo.commons.dto.PacienteResponse;
import com.rodolfo.commons.enums.EstadoRegistro;
import com.rodolfo.commons.exceptions.RecursoNoEncontradoException;
import com.rodolfo.pacientes.entities.Paciente;
import com.rodolfo.pacientes.mappers.PacienteMapper;
import com.rodolfo.pacientes.repositories.PacienteRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService{

    private final PacienteRepository pacienteRepository;

    private final PacienteMapper pacienteMapper;
    private final CitaClient citaClient;
    

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponse> listar() {
    	log.info("Listado de todos los pacientes activos solicitado");
		return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(pacienteMapper::entidadResponse).toList();
    }

    @Override
    public PacienteResponse obtenerPorId(Long id) {
        
        return pacienteMapper.entidadResponse(obtenerPacienteActivoOException(id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPacientePorSinEstado(Long id) {
    	log.info("Buscando paciente sin estado con id: {}", id);
    	
    	return pacienteMapper.entidadResponse(pacienteRepository.findById(id).orElseThrow(() -> 
    	new RecursoNoEncontradoException("Paciente con id: {} no encontrado" + id)));
    	
    }

    @Override
    public PacienteResponse registrar(PacienteRequest request) {
        log.info("Registrando nuevo paciente...");

        validarEmailUnico(request.email());
        validarTelefonoUnico(request.telefono());

        Paciente paciente = pacienteMapper.requestEntidad(request);

        paciente.setImc(paciente.calcularImc());
        paciente.setNumExpediente(paciente.generarNumExpediente());
       

        pacienteRepository.save(paciente);

        log.info("Paciente registrado con éxito: {} ", paciente.getNombre());

        return pacienteMapper.entidadResponse(paciente);
    }

    @Override
    public PacienteResponse actualizar(PacienteRequest request, Long id) {
    	 Paciente paciente = obtenerPacienteActivoOException(id);
    	 
    	 pacienteTieneCitasAsignadas(id);
    	
    	log.info("Actualizando paciente : {} ", paciente.getNombre());
    	

        validarCambiosUnicos(request, id);

        paciente.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.peso(),
                request.estatura(),
                request.email(),
                request.telefono(),
                request.direccion()
                
        );

        paciente.setImc(paciente.calcularImc());
        paciente.setNumExpediente(paciente.generarNumExpediente());


        log.info("Paciente actualizado con éxito: {}", paciente.getNombre());

        return pacienteMapper.entidadResponse(paciente);
    }


    @Override
    public void eliminar(Long id) {

        Paciente paciente = obtenerPacienteActivoOException(id);
        
        log.info("Eliminando Paciente con id {} elimidado", id);
        
        pacienteTieneCitasAsignadas(id);
        
        paciente.setEstadoRegistro(EstadoRegistro.ELIMINADO);
        
        log.info("Paciente con id {} elimidado", id);

    }


    private Paciente obtenerPacienteActivoOException(Long id){
    	log.info("Eliminando paciente con el id: {}", id);
        return pacienteRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(()-> 
        new RecursoNoEncontradoException("Paciente activo no encontrado con el id: " + id));
        
    }
    private void validarEmailUnico(String email) {

        log.info("Validando email único...");

        if (pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                        email,EstadoRegistro.ACTIVO)) 
        {

            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el email: " + email
            );
        }
    }

    private void validarTelefonoUnico(String telefono) {

        log.info("Validando teléfono único...");

        if (pacienteRepository.existsByTelefonoIgnoreCaseAndEstadoRegistro(
                        telefono, EstadoRegistro.ACTIVO))
        {

            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el teléfono: " + telefono);
            
        }
    }

    private void validarCambiosUnicos(PacienteRequest request, Long id) {

        log.info("Validando email al actualizar...");

        if (pacienteRepository .existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                        request.email(), EstadoRegistro.ACTIVO, id  )) {

            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el email: "
                            + request.email() );
        }

        log.info("Validando teléfono al actualizar...");

        if (pacienteRepository .existsByTelefonoIgnoreCaseAndEstadoRegistroAndIdNot(
                        request.telefono(), EstadoRegistro.ACTIVO, id ))
        	
        {
        		throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el teléfono: "
                            + request.telefono() );
        }
        
    }
    
    private void pacienteTieneCitasAsignadas(Long id) {
    	citaClient.pacienteTieneCitasAsignadas(id);
    }
    
	
}
