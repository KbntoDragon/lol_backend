package com.neon.lolCitas.dto;

import com.neon.lolCitas.model.Rol;

/** Body de PUT /api/usuarios/{id}/rol  ->  {"rol":"ADMIN"} o {"rol":"USUARIO"} */
public record CambioRolRequest(Rol rol) {
}
