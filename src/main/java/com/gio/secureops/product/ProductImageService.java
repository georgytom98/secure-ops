package com.gio.secureops.product;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductImageService {
    
    private static final Set<String> ALLOWED_CONTENT_TYPES =
        Set.of("image/jpeg", "image/png", "image/webp");
    
    private static final Pattern SAFE_FILENAME_PATTERN =
        Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9._-]*$");

    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;
    private final Path productImageDirectory;

    public ProductImageService(
        ProductImageRepository productImageRepository,
        ProductRepository productRepository,
        @Value("${app.storage.product-images-directory}") String productImageDirectory
    ) {
        this.productImageRepository = productImageRepository;
        this.productRepository = productRepository;
        this.productImageDirectory = Path.of(productImageDirectory).toAbsolutePath().normalize();
    }

    @Transactional
    public ProductImageResponse uploadProductImage(Long productId, MultipartFile file) {
        validateFile(file);

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId));
        
        ProductImage existingImage = productImageRepository.findByProductId(productId)
            .orElse(null);

        createStorageDirectoryIfNeeded();

        String originalFilename = safeOriginalFilename(file.getOriginalFilename());
        String storedFilename = generateStoredFilename(file.getContentType());
        Path targetPath = resolveSafeTargetPath(storedFilename);

        writeFile(file, targetPath);

        if (existingImage == null) {
            ProductImage saveImage = new ProductImage(
                product,
                originalFilename,
                storedFilename,
                file.getContentType(),
                file.getSize(),
                targetPath.toString()
            );

            ProductImage savedImage = productImageRepository.save(saveImage);
            return toResponse(savedImage);
        }
        
        Path oldStoragePath =
            resolveSafeTargetPath(existingImage.getStoredFilename());

        existingImage.replaceWith(
            originalFilename,
            storedFilename,
            file.getContentType(),
            file.getSize(),
            targetPath.toString()
        );
        
        deleteFileIfExists(oldStoragePath);

        return toResponse(existingImage);
    }

    @Transactional(readOnly = true)
    public ProductImageResponse getProductImageMetaData(Long productId) {
        ProductImage productImage = productImageRepository.findByProductId(productId)
            .orElseThrow(() -> new ProductImageNotFoundException(productId));

        return toResponse(productImage);
    }

    @Transactional(readOnly = true)
    public ProductImageDownload loadProductImage(Long productId) {
        ProductImage productImage = productImageRepository.findByProductId(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId));

        Resource resource = new FileSystemResource(productImage.getStoragePath());

        if (!resource.exists() || !resource.isReadable()) {
            throw new ProductImageNotFoundException(productId);
        }

        return new ProductImageDownload(resource,
            productImage.getContentType(),
            productImage.getOriginalFilename()
        );
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileUploadException("Valid file must be present");
        }
        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new InvalidFileUploadException("Only JPEG, PNG, WEBP images are allowed");
        }

        if (!hasValidImageSignature(file, contentType)) {
            throw new InvalidFileUploadException(
                "File content does not match the declared image type"
            );
        };
    }

    private boolean hasValidImageSignature(MultipartFile file, String contentType) {
        try {
            byte[] header = file.getInputStream().readNBytes(12);

            return switch (contentType) {
                case "image/jpeg" -> isJpeg(header);
                case "image/png" -> isPng(header);
                case "image/webp" -> isWebP(header);
                default -> false;
            };            
        } catch (IOException ex) {
            throw new InvalidFileUploadException("Could not read uploaded file");
        }
    }

	// FF D8 FF
    private boolean isJpeg(byte[] header) {
        return header.length >= 3
            &&(header[0] & 0xFF) == 0xFF 
            &&(header[1] & 0xFF) == 0xD8  
            &&(header[2] & 0xFF) == 0xFF;
    }

    // 89 50 4E 47 0D 0A 1A 0A
    private boolean isPng(byte[] header) {
        return header.length >= 8 
            &&(header[0] & 0xFF) == 0x89 
            && header[1] == 0x50 
            && header[2] == 0x4E 
            && header[3] == 0x47 
            && header[4] == 0x0D 
            && header[5] == 0x0A 
            && header[6] == 0x1A 
            && header[7] == 0x0A;
    }

    // RIFF(0-3) WEBP(8-11)
    private boolean isWebP(byte[] header) {
        return header.length >= 12
            && header[0] == 'R'
            && header[1] == 'I'
            && header[2] == 'F'
            && header[3] == 'F'
            && header[8] == 'W'
            && header[9] == 'E'
            && header[10] == 'B'
            && header[11] == 'P';
    }

    private void createStorageDirectoryIfNeeded() {
        try {
            Files.createDirectories(productImageDirectory);
        } catch (IOException ex) {
            throw new InvalidFileUploadException("could not create storage directory");
        }
    }

    private String safeOriginalFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new InvalidFileUploadException("file is invalid");
        }

        String filename = Path.of(originalFilename).getFileName().toString();

        if (!SAFE_FILENAME_PATTERN.matcher(filename).matches()) {
            throw new InvalidFileUploadException("filename is invalid");
        }

        return filename;
    }

    private String generateStoredFilename(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            throw new InvalidFileUploadException("invalid file content type");
        }

        String fileExtension = getFileExtension(contentType);
        
        if (fileExtension.equals("unknown")) {
            throw new InvalidFileUploadException("unsupported file content type");
        }

        return UUID.randomUUID().toString() + fileExtension;
    }

    private String getFileExtension(String contentType) {
        return switch(contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> "unknown";
        };
    }

    private Path resolveSafeTargetPath(String storedFilename) {
        Path resolvedPath = 
            productImageDirectory.resolve(storedFilename).normalize();
        
        if (!resolvedPath.startsWith(productImageDirectory)) {
            throw new InvalidFileUploadException("invalid file path");
        }

        return resolvedPath;
    }

    private void writeFile(MultipartFile file, Path storagePath) {
        try(InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, storagePath);
        } catch (IOException ex) {
            throw new InvalidFileUploadException("Could not store uploaded file");
        }
    }

    private void deleteFileIfExists(Path storagePath) {
        try {
            Files.deleteIfExists(storagePath);
        } catch (IOException ex) {
            throw new InvalidFileUploadException("Could not delete old product image.");
        }
    }

    private ProductImageResponse toResponse(ProductImage productImage) {
        return new ProductImageResponse(
            productImage.getId(),
            productImage.getProduct().getId(),
            productImage.getOriginalFilename(),
            productImage.getContentType(),
            productImage.getSizeBytes(),
            productImage.getUploadedAt()
        );
    }

    public record ProductImageDownload(
        Resource resource,
        String contentType,
        String originalFilename
    ) {}
}
