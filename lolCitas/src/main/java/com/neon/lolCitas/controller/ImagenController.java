package com.neon.lolCitas.controller;

import com.neon.lolCitas.service.ImgbbService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/imagenes")
public class ImagenController {

	private final ImgbbService imgbb;

	public ImagenController(ImgbbService imgbb) {
		this.imgbb = imgbb;
	}

	/**
	 * Solo ADMIN. Recibe un archivo (form-data, campo "imagen"), lo sube a ImgBB
	 * y responde {"url":"https://i.ibb.co/..."} para guardarla en el campeon o regalo.
	 */
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Map<String, String> subir(@RequestParam(value = "imagen", required = false) MultipartFile imagen) {
		return Map.of("url", imgbb.subir(imagen));
	}
}
