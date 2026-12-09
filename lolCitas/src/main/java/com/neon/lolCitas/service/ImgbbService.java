package com.neon.lolCitas.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.neon.lolCitas.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Set;

/**
 * Sube imagenes a ImgBB (https://api.imgbb.com) y devuelve el enlace publico.
 * La API key vive solo en el servidor (variable IMGBB_API_KEY), nunca en el frontend.
 */
@Service
public class ImgbbService {

	private static final Logger log = LoggerFactory.getLogger(ImgbbService.class);

	/** Debe coincidir con spring.servlet.multipart.max-file-size */
	public static final long MAX_BYTES = 5L * 1024 * 1024;
	private static final Set<String> TIPOS = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

	private final String apiKey;
	private final String url;
	private final RestClient http;

	public ImgbbService(@Value("${app.imgbb.api-key}") String apiKey, @Value("${app.imgbb.url}") String url) {
		this.apiKey = apiKey;
		this.url = url;
		JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
		fabrica.setReadTimeout(Duration.ofSeconds(40));
		// Buffering: arma el cuerpo completo antes de enviarlo, asi viaja con Content-Length
		this.http = RestClient.builder().requestFactory(new BufferingClientHttpRequestFactory(fabrica)).build();
	}

	/** Sube el archivo a ImgBB y devuelve la URL directa de la imagen (https://i.ibb.co/...). */
	public String subir(MultipartFile archivo) {
		if (apiKey == null || apiKey.isBlank()) {
			throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
					"La subida de imágenes no está configurada en el servidor (falta IMGBB_API_KEY).", "imagen");
		}
		if (archivo == null || archivo.isEmpty()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Elige una imagen para subir.", "imagen");
		}
		if (archivo.getSize() > MAX_BYTES) {
			throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "La imagen pesa más de 5 MB.", "imagen");
		}
		if (!TIPOS.contains(String.valueOf(archivo.getContentType()))) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Formato no permitido. Usa JPG, PNG, WEBP o GIF.", "imagen");
		}

		byte[] bytes;
		try {
			bytes = archivo.getBytes();
		} catch (IOException e) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "No se pudo leer el archivo.", "imagen");
		}
		if (!esImagen(bytes)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "El archivo no es una imagen válida.", "imagen");
		}

		// ImgBB recibe la imagen en base64 en el campo "image" y la key como parametro de la URL
		MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
		form.add("image", Base64.getEncoder().encodeToString(bytes));
		form.add("name", nombreLimpio(archivo.getOriginalFilename()));
		URI destino = UriComponentsBuilder.fromUriString(url).queryParam("key", apiKey).encode().build().toUri();

		RespuestaImgbb respuesta;
		try {
			respuesta = http.post().uri(destino)
					.contentType(MediaType.MULTIPART_FORM_DATA)
					.body(form)
					.retrieve()
					.body(RespuestaImgbb.class);
		} catch (RestClientResponseException e) {
			// No se registra la URL: lleva la API key
			log.warn("ImgBB respondio {}: {}", e.getStatusCode(), recortar(e.getResponseBodyAsString()));
			throw new ApiException(HttpStatus.BAD_GATEWAY,
					"ImgBB rechazó la imagen. Revisa el archivo o la API key e inténtalo de nuevo.", "imagen");
		} catch (ResourceAccessException e) {
			log.warn("No se pudo conectar con ImgBB ({})", e.getCause() != null ? e.getCause().getClass().getSimpleName() : "sin detalle");
			throw new ApiException(HttpStatus.BAD_GATEWAY,
					"No se pudo conectar con ImgBB. Inténtalo de nuevo en un momento.", "imagen");
		}

		if (respuesta == null || respuesta.data() == null || respuesta.data().url() == null) {
			throw new ApiException(HttpStatus.BAD_GATEWAY, "ImgBB no devolvió la dirección de la imagen.", "imagen");
		}
		return respuesta.data().url();
	}

	/** Revisa los primeros bytes del archivo (no basta con confiar en la extension). */
	static boolean esImagen(byte[] b) {
		if (b.length < 12) return false;
		boolean jpg = (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
		boolean png = Arrays.equals(Arrays.copyOfRange(b, 0, 8),
				new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'});
		String inicio = new String(b, 0, 12, StandardCharsets.ISO_8859_1);
		boolean gif = inicio.startsWith("GIF87a") || inicio.startsWith("GIF89a");
		boolean webp = inicio.startsWith("RIFF") && inicio.substring(8, 12).equals("WEBP");
		return jpg || png || gif || webp;
	}

	private static String nombreLimpio(String original) {
		String base = original == null ? "" : original.replaceFirst("\\.[^.]*$", "");
		base = base.replaceAll("[^A-Za-z0-9_-]", "-");
		if (base.isBlank()) base = "imagen";
		return base.length() > 50 ? base.substring(0, 50) : base;
	}

	private static String recortar(String texto) {
		return texto == null ? "" : texto.length() > 300 ? texto.substring(0, 300) + "…" : texto;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record RespuestaImgbb(Datos data, Boolean success) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Datos(String url) {
	}
}
