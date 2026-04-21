package com.rodolfo.pacientes.entities;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.stereotype.Service;

import com.rodolfo.commons.enums.EstadoRegistro;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "pacientes")
public class Paciente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paciente")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "apellido_paterno", nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", nullable = false, length = 50)
    private String apellidoMaterno;

    @Column(name = "edad", nullable = false)
    private Integer edad;

    @Column(name = "peso", nullable = false)
    private BigDecimal peso;

    @Column(name = "estatura", nullable = false)
    private BigDecimal estatura;

    @Column(name = "imc", nullable = false)
    private BigDecimal imc;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "num_expediente", nullable = false, length = 20)
    private String numExpediente;

    @Column(name = "telefono", nullable = false, length = 10)
    private String telefono;

    @Column(name = "direccion", nullable = false, length = 150)
    private String direccion;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "estado_registro", nullable = false)
    private EstadoRegistro estadoRegistro;


    public  void actualizar(String nombre, String apellidoPaterno, String apellidoMaterno, Integer edad, BigDecimal peso, 
    		BigDecimal estatura, String email, String telefono, String direccion) {

        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.edad = edad;
        this.peso = peso;
        this.estatura = estatura;
        this.imc = this.calcularImc();
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
        this.numExpediente = this.generarNumExpediente();
        
       
    }
    
    public BigDecimal calcularImc() {
    	return this.peso.divide(estatura.multiply(estatura), 2, RoundingMode.HALF_UP);
    	
    }
    
    public String generarNumExpediente() {
    	
    	StringBuilder expediente = new StringBuilder();
    	for(char c : this.telefono.toCharArray())
    		expediente.append(c).append("x");
    	
    	return expediente.toString();
    	
    }
    
    
}
