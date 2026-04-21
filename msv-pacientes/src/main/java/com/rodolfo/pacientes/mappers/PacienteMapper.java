package com.rodolfo.pacientes.mappers;

import com.rodolfo.commons.dto.PacienteRequest;
import com.rodolfo.commons.dto.PacienteResponse;
import com.rodolfo.commons.enums.EstadoRegistro;
import com.rodolfo.commons.mappers.CommonMapper;
import com.rodolfo.pacientes.entities.Paciente;
import org.springframework.stereotype.Component;


@Component
public class PacienteMapper implements CommonMapper<PacienteRequest, PacienteResponse, Paciente>{
    @Override
    public Paciente requestEntidad(PacienteRequest request) {
        if(request == null) return null;

        return Paciente.builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .edad(request.edad())
                .peso(request.peso())
                .estatura(request.estatura())
                .email(request.email())
                .telefono(request.telefono())
                .direccion(request.direccion())
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }

    @Override
    public PacienteResponse entidadResponse(Paciente entidad) {
        if (entidad == null) return null;


        return  new PacienteResponse(
                entidad.getId(),
                String.join("",
                        entidad.getNombre(),
                        entidad.getApellidoPaterno(),
                        entidad.getApellidoMaterno()
                ),
                entidad.getEdad(),
                entidad.getPeso(),
                entidad.getEstatura(),
                entidad.getImc(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidad.getDireccion(),
                entidad.getNumExpediente()
                );
    }
}
