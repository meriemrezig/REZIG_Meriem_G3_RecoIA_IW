package com.recoia.catalog.service;

import com.recoia.catalog.exception.ApiException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Stockage des images sur disque. Le type est déduit du contenu réel, pas du nom du fichier. */
@Service
public class ImageStorageService {

    private static final Pattern FILE_NAME = Pattern.compile("[a-f0-9-]{36}\\.(png|jpg|webp)");

    private final Path directory;

    public ImageStorageService(@Value("${recoia.storage.directory}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    /** @return l'adresse publique de l'image enregistrée */
    public String store(MultipartFile file) {
        try {
            byte[] content = file.getBytes();
            String extension = detectExtension(content);
            Files.createDirectories(directory);
            String name = UUID.randomUUID() + "." + extension;
            Files.write(directory.resolve(name), content);
            return "/api/catalog/images/" + name;
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible d'enregistrer l'image", e);
        }
    }

    public Resource load(String name) {
        // le motif strict interdit tout chemin du type « ../ »
        if (!FILE_NAME.matcher(name).matches() || !Files.isRegularFile(directory.resolve(name))) {
            throw ApiException.notFound("Image introuvable");
        }
        return new FileSystemResource(directory.resolve(name));
    }

    static String detectExtension(byte[] c) {
        if (c.length > 8 && (c[0] & 0xFF) == 0x89 && c[1] == 'P' && c[2] == 'N' && c[3] == 'G') {
            return "png";
        }
        if (c.length > 3 && (c[0] & 0xFF) == 0xFF && (c[1] & 0xFF) == 0xD8 && (c[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (c.length > 12 && c[0] == 'R' && c[1] == 'I' && c[2] == 'F' && c[3] == 'F'
                && c[8] == 'W' && c[9] == 'E' && c[10] == 'B' && c[11] == 'P') {
            return "webp";
        }
        throw ApiException.badRequest("Format d'image non pris en charge (PNG, JPEG ou WebP)");
    }
}
