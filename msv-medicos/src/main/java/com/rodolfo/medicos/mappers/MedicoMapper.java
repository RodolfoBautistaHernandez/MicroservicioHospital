package com.rodolfo.medicos.mappers;

import com.rodolfo.commons.dto.MedicoResponse;
import com.rodolfo.commons.dto.MedicosRequest;
import com.rodolfo.commons.enums.EstadoRegistro;
import com.rodolfo.commons.mappers.CommonMapper;


import com.rodolfo.medicos.entities.Medico;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class MedicoMapper implements  CommonMapper <MedicosRequest, MedicoResponse, Medico>{
	  @Override
	    public Medico requestEntidad(MedicosRequest request) {
	        if (request == null) return null;

	        return Medico.builder()
	                .nombre(request.nombre())
	                .apellidoPaterno(request.apellidoPaterno())
	                .apellidoMaterno(request.apellidoMaterno())
	                .edad(request.edad())
	                .email(request.email())
	                .telefono(request.telefono())
	                .cedulaProfesional(request.cedulaProfesional())
	                .estadoRegistro(EstadoRegistro.ACTIVO)
	                .build();

	    }

	    @Override
	    public MedicoResponse entidadResponse(Medico entidad) {
	        if (entidad == null) return null;

	        return new MedicoResponse(
	                entidad.getId(),
	                String.join(" ",
	                        entidad.getNombre(),
	                        entidad.getApellidoPaterno(),
	                        entidad.getApellidoMaterno()),
	                entidad.getEdad(),
	                entidad.getEmail(),
	                entidad.getTelefono(),
	                entidad.getCedulaProfesional(),
	                entidad.getIdEspecialidad().getDescripcion(),
	                entidad.getDisponibilidad().getDescripcion());
	    }
}
