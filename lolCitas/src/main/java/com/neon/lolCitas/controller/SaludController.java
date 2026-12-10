package com.neon.lolCitas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Publico. GET (o HEAD) /api/salud -> {"estado":"ok"}
 * Lo usan el servicio externo que "despierta" a Render cada pocos minutos
 * y el Health Check de Render. No consulta la base de datos, asi Neon puede dormir.
 */
@RestController
public class SaludController {

	@GetMapping("/api/salud")
	public Map<String, String> salud() {
		return Map.of("estado", "ok");
	}
}
