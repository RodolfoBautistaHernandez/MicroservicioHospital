package com.rodolfo.citas.mappers;

import java.math.BigDecimal;

import org.hibernate.annotations.Comment;
import org.springframework.stereotype.Component;

import com.rodolfo.citas.dto.CitaRequest;
import com.rodolfo.citas.dto.CitaResponse;
import com.rodolfo.citas.entities.Cita;
import com.rodolfo.citas.enums.EstadoCita;
import com.rodolfo.commons.dto.DatosMedico;
import com.rodolfo.commons.dto.DatosPaciente;
import com.rodolfo.commons.dto.MedicoResponse;
import com.rodolfo.commons.dto.PacienteResponse;
import com.rodolfo.commons.enums.EstadoRegistro;
import com.rodolfo.commons.mappers.CommonMapper;

@Component
public class CitaMapper implements CommonMapper<CitaRequest, CitaResponse, Cita>{

	@Override
	public Cita requestEntidad(CitaRequest request) {
		if(request == null) return null;
		
		return Cita.builder()
				.idPaciente(request.idPaciente())
				.idMedico(request.idMedico())
				.fechaCita(request.fechaCita())
				.sintomas(request.sintomas())
				.estadoCita(EstadoCita.PENDIENTE)
				.estadoRegistro(EstadoRegistro.ACTIVO)
				.build();
	}

	@Override
	public CitaResponse entidadResponse(Cita entidad) {
		if(entidad == null) return null;
		return new CitaResponse(
				entidad.getId(),
				null,
				null,
				entidad.getFechaCita(),
				entidad.getSintomas(),
				entidad.getEstadoCita().getDescripcion());
	}
	
	public CitaResponse entidadResponse(Cita entidad, PacienteResponse paciente, MedicoResponse medico ) {
		if(entidad == null) return null;
		return new CitaResponse(
				entidad.getId(),
				this.pacienteResponseADatosPaciente(paciente),
				this.medicoResponseADatosMedico(medico),
				entidad.getFechaCita(),
				entidad.getSintomas(),
				entidad.getEstadoCita().getDescripcion());
	}
	
	private DatosPaciente pacienteResponseADatosPaciente(PacienteResponse paciente) {
		if(paciente == null) return null;
		
		return new DatosPaciente(
				paciente.nombre(),
				paciente.numExpediente(),
				paciente.edad() + "años.",
				paciente.peso() + "kg.",
				paciente.estatura() + "m.",
				paciente.imc() + "",
				paciente.telefono()
				);
		
	}
	
	private DatosMedico medicoResponseADatosMedico(MedicoResponse medico) {
		if(medico == null) return null;
		
		return new DatosMedico(
				medico.nombre(),
				medico.cedulaProfesional(),
				medico.especialidad()
				);
		
	}
	
	private String clasificacionIMC(BigDecimal imc) {
		
		if (imc.compareTo(new BigDecimal("18.5")) < 0) return "Bajo peso";
	    if (imc.compareTo(new BigDecimal("25")) < 0) return "Peso normal";
	    if (imc.compareTo(new BigDecimal("30")) < 0) return "Sobre peso";
	    if (imc.compareTo(new BigDecimal("35")) < 0) return "Obesidad grado I";
	    if (imc.compareTo(new BigDecimal("40")) < 0) return "Obesidad grado II";
	    
	    return "Obesidad grado III";
	}

}
