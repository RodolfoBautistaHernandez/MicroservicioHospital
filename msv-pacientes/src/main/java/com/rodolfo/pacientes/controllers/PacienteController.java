package com.rodolfo.pacientes.controllers;

import com.rodolfo.commons.controllers.CommonController;
import com.rodolfo.commons.dto.MedicoResponse;
import com.rodolfo.commons.dto.PacienteRequest;
import com.rodolfo.commons.dto.PacienteResponse;
import com.rodolfo.pacientes.services.PacienteService;

import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class PacienteController extends CommonController<PacienteRequest, PacienteResponse, PacienteService>{
    public PacienteController(PacienteService service) {
        super(service);
        
    }
    
    @GetMapping("/id-paciente/{id}")
    public ResponseEntity<PacienteResponse>obtenerMedicoPorIdSinEstado(
    		@PathVariable @Positive (message = "El id debe ser positivo") Long id){
    	return ResponseEntity.ok(service.obtenerPacientePorSinEstado(id));
    	
    }
    
}
