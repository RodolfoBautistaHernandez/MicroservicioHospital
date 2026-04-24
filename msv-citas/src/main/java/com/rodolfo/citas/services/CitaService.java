package com.rodolfo.citas.services;


import com.rodolfo.citas.dto.CitaRequest;
import com.rodolfo.citas.dto.CitaResponse;
import com.rodolfo.commons.services.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse>{
	
	void actualizarEstadoCita(Long idCita, Long idEstadoCita);
	
	void medicoTieneCitasAsignadas(Long idMedico);
	
	void pacienteTieneCitasAsignadas(Long idPaciente);
	

}
