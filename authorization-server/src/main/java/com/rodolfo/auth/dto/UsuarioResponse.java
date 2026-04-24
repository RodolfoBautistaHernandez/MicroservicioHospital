package com.rodolfo.auth.dto;

import java.util.Set;

public record UsuarioResponse(
		String username,
		Set<String> roles
) {}