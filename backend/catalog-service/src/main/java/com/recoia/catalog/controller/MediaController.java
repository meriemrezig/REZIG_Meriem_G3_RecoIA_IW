package com.recoia.catalog.controller;

import com.recoia.catalog.dto.ImageUploadResponse;
import com.recoia.catalog.dto.ImportReport;
import com.recoia.catalog.service.ImageStorageService;
import com.recoia.catalog.service.ImportService;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Envoi et diffusion des images, import de fichiers. */
@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class MediaController {

    private final ImageStorageService images;
    private final ImportService importService;

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImageUploadResponse upload(@RequestParam("file") MultipartFile file) {
        return new ImageUploadResponse(images.store(file));
    }

    @GetMapping("/images/{name}")
    public ResponseEntity<Resource> image(@PathVariable String name) {
        Resource image = images.load(name);
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(image).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)))
                .body(image);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportReport importFile(@RequestParam("file") MultipartFile file) {
        return importService.importFile(file);
    }
}
