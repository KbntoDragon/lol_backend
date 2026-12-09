package com.neon.lolCitas.config;

import com.neon.lolCitas.exception.ApiException;
import com.neon.lolCitas.model.Rol;
import com.neon.lolCitas.model.Usuario;
import com.neon.lolCitas.repository.UsuarioRepository;
import com.neon.lolCitas.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protege las rutas de administrador.
 * - GET de /api/campeones y /api/productos: publico (lo usa la pagina normal).
 * - POST/PUT/DELETE de campeones y productos, subir imagenes (/api/imagenes)
 *   y todo /api/usuarios (salvo login y registro):
 *   necesitan el header "Authorization: Bearer <token>" de un usuario con rol ADMIN.
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

	/** Atributo de la peticion con el id del admin que la hace */
	public static final String USUARIO_ACTUAL = "usuarioActualId";

	private final TokenService tokens;
	private final UsuarioRepository usuarios;

	public AdminInterceptor(TokenService tokens, UsuarioRepository usuarios) {
		this.tokens = tokens;
		this.usuarios = usuarios;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		String metodo = request.getMethod();
		if ("OPTIONS".equals(metodo)) {
			return true; // preflight de CORS
		}
		boolean esUsuarios = request.getRequestURI().startsWith("/api/usuarios");
		if (!esUsuarios && "GET".equals(metodo)) {
			return true; // ver campeones y regalos es publico
		}

		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith("Bearer ")) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión como administrador.", null);
		}
		Long id = tokens.leerUsuarioId(header.substring(7).trim());
		Usuario usuario = id == null ? null : usuarios.findById(id).orElse(null);
		if (usuario == null) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Tu sesión expiró. Vuelve a iniciar sesión.", null);
		}
		if (usuario.getRol() != Rol.ADMIN) {
			throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permisos de administrador.", null);
		}
		request.setAttribute(USUARIO_ACTUAL, usuario.getId());
		return true;
	}
}
