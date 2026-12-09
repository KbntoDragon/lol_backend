package com.neon.lolCitas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<Map<String, String>> manejar(ApiException ex) {
		Map<String, String> body = new LinkedHashMap<>();
		body.put("error", ex.getMessage());
		if (ex.getCampo() != null) {
			body.put("campo", ex.getCampo());
		}
		return ResponseEntity.status(ex.getStatus()).body(body);
	}

	/** Archivo mas grande que spring.servlet.multipart.max-file-size */
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<Map<String, String>> archivoGrande(MaxUploadSizeExceededException ex) {
		return manejar(new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "La imagen pesa más de 5 MB.", "imagen"));
	}
}
