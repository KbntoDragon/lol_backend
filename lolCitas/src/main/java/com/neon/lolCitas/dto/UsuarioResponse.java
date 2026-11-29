package com.neon.lolCitas.dto;

import com.neon.lolCitas.model.Rol;
import com.neon.lolCitas.model.Usuario;

import java.time.LocalDateTime;

/** Lo que la API devuelve de un usuario (sin la contrasena). */
public record UsuarioResponse(Long id, String nombre, String correo, Rol rol, LocalDateTime fechaRegistro) {

	public static UsuarioResponse de(Usuario u) {
		return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getRol(), u.getFechaRegistro());
	}
}
