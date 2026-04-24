package com.rodolfo.medicos.services;

import com.rodolfo.commons.dto.MedicoResponse;
import com.rodolfo.commons.dto.MedicosRequest;
import com.rodolfo.commons.services.CrudService;

public interface MedicoService extends CrudService <MedicosRequest, MedicoResponse>{
	
	MedicoResponse obtenerMedicoPorIdSinEstado(Long id);
	
	void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);
	
	MedicoResponse medicoDisponible(Long idMedico);
}
