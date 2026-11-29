package com.neon.lolCitas.controller;

import com.neon.lolCitas.config.AdminInterceptor;
import com.neon.lolCitas.dto.CambioRolRequest;
import com.neon.lolCitas.dto.LoginRequest;
import com.neon.lolCitas.dto.RegistroRequest;
import com.neon.lolCitas.dto.SesionResponse;
import com.neon.lolCitas.dto.UsuarioResponse;
import com.neon.lolCitas.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final UsuarioService service;

	public UsuarioController(UsuarioService service) {
		this.service = service;
	}

	/**
	 * Publico.
	 * Body: {"nombre":"AhriMain#LAS","correo":"ahri@correo.com","password":"Clave123"}
	 * 201 -> {"id":1,"nombre":"...","correo":"...","rol":"USUARIO","fechaRegistro":"..."}
	 * 400 -> datos invalidos, 409 -> correo ya registrado
	 */
	@PostMapping("/registro")
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponse registrar(@RequestBody RegistroRequest req) {
		return service.registrar(req);
	}

	/**
	 * Publico.
	 * Body: {"correo":"ahri@correo.com","password":"Clave123"}
	 * 200 -> {"id":1,"nombre":"...","correo":"...","rol":"USUARIO","token":"eyJ..."}
	 * 401 -> correo o contrasena incorrectos
	 */
	@PostMapping("/login")
	public SesionResponse login(@RequestBody LoginRequest req) {
		return service.login(req);
	}

	// ===== Solo ADMIN (header Authorization: Bearer <token>) =====

	@GetMapping
	public List<UsuarioResponse> listar() {
		return service.listar();
	}

	/** Body: {"rol":"ADMIN"} o {"rol":"USUARIO"} */
	@PutMapping("/{id}/rol")
	public UsuarioResponse cambiarRol(@PathVariable Long id, @RequestBody CambioRolRequest req,
			@RequestAttribute(AdminInterceptor.USUARIO_ACTUAL) Long adminId) {
		return service.cambiarRol(id, req.rol(), adminId);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void eliminar(@PathVariable Long id, @RequestAttribute(AdminInterceptor.USUARIO_ACTUAL) Long adminId) {
		service.eliminar(id, adminId);
	}
}
