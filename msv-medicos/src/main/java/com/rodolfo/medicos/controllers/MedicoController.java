package com.rodolfo.medicos.controllers;


import com.rodolfo.commons.controllers.CommonController;
import com.rodolfo.commons.dto.MedicoResponse;
import com.rodolfo.commons.dto.MedicosRequest;
import com.rodolfo.medicos.services.MedicoService;

import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class MedicoController extends CommonController<MedicosRequest, MedicoResponse, MedicoService>{
    public MedicoController(MedicoService serice) {
        super(serice);
    }
    
    @GetMapping("/id-medico/{id}")
    public ResponseEntity<MedicoResponse>obtenerMedicoPorIdSinEstado(
    		@PathVariable @Positive (message = "El id debe ser positivo") Long id){
    	return ResponseEntity.ok(service.obtenerMedicoPorIdSinEstado(id));
    }
    
    @PutMapping("/{idMedico}/disponibilidad/{idDisponibilidad}")
    public ResponseEntity<Void>actualizarDisponibilidadMedico(
    		@PathVariable @Positive (message = "El idmedico debe ser positivo") Long idMedico,
    		@PathVariable @Positive (message = "El idDisponibilidad debe ser positivo") Long idDisponibilidad){
    	service.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);
    	return ResponseEntity.noContent().build();
    }
}
