package com.rodolfo.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.rodolfo.commons.dto.MedicoResponse;


@FeignClient(name = "msv-medicos")
public interface MedicoClient {
	
	@GetMapping("/{id}")
	MedicoResponse obtenerMedicoActivoPorId(@PathVariable Long id);

	@GetMapping("/id-medico/{id}")
	MedicoResponse obtenerMedicoPorIdSinEstado(@PathVariable Long id);
	
	@PutMapping("/{idMedico}/disponibilidad/{idDisponibilidad}")
    Void actualizarDisponibilidadMedico(
    		@PathVariable Long idMedico,
    		@PathVariable Long idDisponibilidad);
}
