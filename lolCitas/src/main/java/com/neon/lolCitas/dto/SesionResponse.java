package com.neon.lolCitas.dto;

import com.neon.lolCitas.model.Rol;
import com.neon.lolCitas.model.Usuario;

/** Respuesta del login: datos del usuario + token para las rutas de admin. */
public record SesionResponse(Long id, String nombre, String correo, Rol rol, String token) {

	public static SesionResponse de(Usuario u, String token) {
		return new SesionResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getRol(), token);
	}
}
