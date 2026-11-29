package com.neon.lolCitas.service;

import com.neon.lolCitas.model.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Crea y verifica los tokens JWT que se entregan al hacer login.
 * El token solo guarda el id del usuario; el rol se consulta en la BD en cada peticion de admin,
 * asi un usuario al que se le quita el rol ADMIN pierde el acceso de inmediato.
 */
@Service
public class TokenService {

	private static final Logger log = LoggerFactory.getLogger(TokenService.class);

	private final SecretKey clave;
	private final Duration duracion;

	public TokenService(@Value("${app.jwt.secret}") String secreto, @Value("${app.jwt.horas}") long horas) {
		byte[] bytesClave;
		if (secreto == null || secreto.isBlank()) {
			log.warn("JWT_SECRET no configurada: se usa una clave temporal (las sesiones se pierden al reiniciar)");
			bytesClave = new byte[32];
			new SecureRandom().nextBytes(bytesClave);
		} else {
			// SHA-256 deja la clave siempre en 32 bytes, lo que pide HS256
			bytesClave = sha256(secreto);
		}
		this.clave = Keys.hmacShaKeyFor(bytesClave);
		this.duracion = Duration.ofHours(horas);
	}

	public String crear(Usuario usuario) {
		Instant ahora = Instant.now();
		return Jwts.builder()
				.subject(String.valueOf(usuario.getId()))
				.issuedAt(Date.from(ahora))
				.expiration(Date.from(ahora.plus(duracion)))
				.signWith(clave)
				.compact();
	}

	/** Devuelve el id del usuario del token, o null si el token es invalido o expiro. */
	public Long leerUsuarioId(String token) {
		try {
			String sub = Jwts.parser().verifyWith(clave).build()
					.parseSignedClaims(token).getPayload().getSubject();
			return Long.valueOf(sub);
		} catch (JwtException | IllegalArgumentException e) {
			return null;
		}
	}

	private static byte[] sha256(String texto) {
		try {
			return MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
