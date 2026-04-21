package com.rodolfo.pacientes.services;

import com.rodolfo.commons.dto.PacienteRequest;
import com.rodolfo.commons.dto.PacienteResponse;
import com.rodolfo.commons.services.CrudService;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse>{
	
	PacienteResponse obtenerPacientePorSinEstado(Long id);
}
