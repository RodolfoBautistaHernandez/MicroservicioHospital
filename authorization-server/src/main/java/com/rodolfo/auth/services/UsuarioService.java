package com.rodolfo.auth.services;

import java.util.Set;

import com.rodolfo.auth.dto.UsuarioRequest;
import com.rodolfo.auth.dto.UsuarioResponse;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse eliminar(String username);
}