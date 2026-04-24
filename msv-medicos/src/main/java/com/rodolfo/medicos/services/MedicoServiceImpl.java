package com.rodolfo.medicos.services;


import com.rodolfo.commons.clients.CitaClient;
import com.rodolfo.commons.dto.MedicoResponse;
import com.rodolfo.commons.dto.MedicosRequest;
import com.rodolfo.commons.enums.DisponibilidadMedico;
import com.rodolfo.commons.enums.EspecialidadMedico;
import com.rodolfo.commons.enums.EstadoRegistro;
import com.rodolfo.commons.exceptions.RecursoNoEncontradoException;
import com.rodolfo.medicos.entities.Medico;

import com.rodolfo.medicos.mappers.MedicoMapper;
import com.rodolfo.medicos.repositories.MedicoRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class MedicoServiceImpl implements  MedicoService{

	private final MedicoRepository medicoRepository;
    private final MedicoMapper medicoMapper;
    private final CitaClient citaClient;

    @Override
    public List<MedicoResponse> listar() {
            return estadoMedico(EstadoRegistro.ACTIVO);
    }

    @Override
    public MedicoResponse obtenerPorId(Long id) {
    	//validarEstadoPorId(EstadoRegistro.ACTIVO, id);
        return medicoMapper.entidadResponse(obtenerMedicoActivoOException (id));
        
    }

    @Override
    public MedicoResponse obtenerMedicoPorIdSinEstado(Long id) {
    	return medicoMapper.entidadResponse(obtenerMedicoActivoOException(id));
    }
    
    @Override
    public MedicoResponse medicoDisponible(Long idMedico) {
        Medico medico = obtenerMedicoActivoOException(idMedico);
        
        if (medico.getDisponibilidad() != DisponibilidadMedico.DISPONIBLE) {
            throw new IllegalStateException("El médico no está disponible");
        }
        
        return medicoMapper.entidadResponse(medico);
    }

    @Override
    public MedicoResponse registrar(MedicosRequest request) {

        validarEmailPorEstado(request.email(), EstadoRegistro.ACTIVO);
        validarTelefonoPorEstado(request.telefono(), EstadoRegistro.ACTIVO);
        validarCedulaUnica(request.cedulaProfesional(),EstadoRegistro.ACTIVO);
        
        Medico medico = medicoMapper.requestEntidad(request);
        
        medico.setIdEspecialidad(
        		EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad())
        		);
        
        medico.setDisponibilidad(DisponibilidadMedico.DISPONIBLE);
        
        medicoRepository.save(medico);
        
        log.info("Nuevo Medico {} registrado" , medico.getNombre());
        return medicoMapper.entidadResponse(medico);
    }

    @Override
    public MedicoResponse actualizar(MedicosRequest request, Long id) {
        Medico medico = obtenerMedicoActivoOException(id);

        medicoTieneCitasAsignadas(id);
        
        validarActualizarUnicos(request, EstadoRegistro.ACTIVO,id);
        
        medico.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.email(),
                request.telefono(),
                request.cedulaProfesional(),
                EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad()));
        
        log.info("Médico actualizado con éxito: {})" + id);

        return medicoMapper.entidadResponse(medico);

    }

    @Override
    public void eliminar(Long id) {
    	log.info("Eliminando Médico con id {} )" + id);
        Medico medico = obtenerMedicoActivoOException(id);
        
        medicoTieneCitasAsignadas(id);
        medico.eliminar();
        
        log.info("Médico con id {} ha sido eliminado)" + id);
        
        
    }
    
    public void actualizarDisponibilidadMedico(Long idMedico, Long idDsiponibilidad) {
    	Medico medico = obtenerMedicoActivoOException(idMedico);
    	
    	DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico.
    			obtenerDisponibilidadPorCodigo(idDsiponibilidad);
    	
    	if(medico.getDisponibilidad()== nuevaDisponibilidad)
    		return;
    	
    	DisponibilidadMedico anteriorDisponibilidad = medico.getDisponibilidad();
    	
    	medico.setDisponibilidad(nuevaDisponibilidad);
    	
    	log.info("Disponibilidad del médico con id {} cambio de {} a {} ", idMedico, anteriorDisponibilidad, 
    			nuevaDisponibilidad);
    	
    	
    }
    
    

    private Medico obtenerMedicoActivoOException(Long id){
    	
        return medicoRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(()-> 
        new RecursoNoEncontradoException("Medico no encontrado con el id "+ id));
        
        
    }

    private List<MedicoResponse> estadoMedico(EstadoRegistro estados) {
        return medicoRepository.findByEstadoRegistro(estados)
                .stream()
                .map(medicoMapper::entidadResponse)
                .toList();
    }

    /*private void validarEstadoPorId(EstadoRegistro estados, Long id) {
        log.info("validando estado por id...");
        if (!medicoRepository.existsByEstadoRegistroAndId(estados, id))
            throw new IllegalArgumentException("El medico no se encuetra activo con el id: " + id);
    }*/

    private void validarEmailPorEstado(String email, EstadoRegistro estados) {
        log.info("validando email por estado...");
        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistro(email, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un medico con el emial: " + email);
    }
    
    private void validarCedulaUnica(String cedulaProfesional, EstadoRegistro estados) {
        log.info("validando email por estado...");
        if (medicoRepository.existsByCedulaProfesionalAndEstadoRegistro(cedulaProfesional, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un medico con la cedula profesional: " + cedulaProfesional);
    }

    private void validarTelefonoPorEstado(String telefono, EstadoRegistro estados) {
        log.info("validando email por estado...");
        if (medicoRepository.existsByTelefonoAndEstadoRegistro(telefono, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un medico con el telefono: " + telefono);
    }

    private void validarActualizarUnicos(MedicosRequest request, EstadoRegistro estados, Long id) {
        log.info("validando actualizacion por estado...");
        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(request.email(), EstadoRegistro.ACTIVO, id))
            throw new IllegalArgumentException("Ya existe un medico con el emial: " + request.email());

        if (medicoRepository.existsByTelefonoAndEstadoRegistroAndIdNot(request.telefono(), EstadoRegistro.ACTIVO, id))
            throw new IllegalArgumentException("Ya existe un medico con el telefono: " + request.telefono());
    
        if (medicoRepository.existsByCedulaProfesionalAndIdNotAndEstadoRegistro(request.cedulaProfesional(),id , EstadoRegistro.ACTIVO))
        	throw new IllegalArgumentException("Ya existe un medico con la cedula profesional: " + request.telefono());
        
    }
 
    private void medicoTieneCitasAsignadas(Long id) {
    	citaClient.medicoTieneCitasAsignadas(id);
    }

	
	


}
