package com.erp.employee.service;

import com.erp.employee.config.AppProperties;
import com.erp.employee.exception.ApiException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/** Stores photographs on disk; only the generated file name goes to the database. */
@Service
public class FileStorageService {

    private static final Pattern SAFE_NAME = Pattern.compile("^[a-f0-9-]{36}\\.(jpg|png)$");
    private static final long MAX_BYTES = 2L * 1024 * 1024;
    private final Path root;

    public FileStorageService(AppProperties props) throws IOException {
        this.root = Paths.get(props.getUploadDir()).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    /** Validates and saves an image, returns the stored file name. */
    public String store(MultipartFile file) {
        if (file.getSize() > MAX_BYTES) throw invalid("Photograph must be 2 MB or smaller.");
        String type = file.getContentType();
        String ext;
        if ("image/jpeg".equals(type)) ext = "jpg";
        else if ("image/png".equals(type)) ext = "png";
        else throw invalid("Photograph must be a JPG or PNG image.");

        try (InputStream in = file.getInputStream()) {
            if (ImageIO.read(in) == null) throw invalid("The uploaded file is not a valid image.");
        } catch (IOException e) {
            throw invalid("The uploaded file could not be read.");
        }
        String name = UUID.randomUUID() + "." + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the photograph. Try again.");
        }
        return name;
    }

    public void delete(String name) {
        if (name == null || !SAFE_NAME.matcher(name).matches()) return;
        try { Files.deleteIfExists(root.resolve(name)); } catch (IOException ignored) { }
    }

    public Resource load(String name) {
        if (name == null || !SAFE_NAME.matcher(name).matches())
            throw new ApiException(HttpStatus.NOT_FOUND, "Photograph not found.");
        Path p = root.resolve(name).normalize();
        if (!p.startsWith(root) || !Files.isReadable(p))
            throw new ApiException(HttpStatus.NOT_FOUND, "Photograph not found.");
        return new FileSystemResource(p);
    }

    private ApiException invalid(String msg) {
        return new ApiException(HttpStatus.BAD_REQUEST, msg, Map.of("photo", msg));
    }
}
