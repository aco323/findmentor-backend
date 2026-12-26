
package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.ad.dto.AdImageResponse;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Ad Images", description = "Endpoints for uploading, retrieving and deleting ad images")
public class AdImageController {

    private final AdImageService adImageService;

    public AdImageController(AdImageService adImageService) {
        this.adImageService = adImageService;
    }

    @Operation(
            summary = "Upload ad images",
            description = "Uploads one or more JPEG, PNG or WebP images for an ad. Maximum 10 images per ad, with a maximum size of 5 MB per image."
    )
    @PostMapping(
            value = "/ads/{adId}/images",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public List<AdImageResponse> uploadImages(
            @PathVariable Long adId,
            @RequestParam("files") List<MultipartFile> files
    ) {
        return adImageService.uploadImages(adId, files);
    }

    @Operation(
            summary = "Get ad images",
            description = "Returns metadata and URLs for all images belonging to a specific ad."
    )
    @GetMapping("/ads/{adId}/images")
    public List<AdImageResponse> getImages(@PathVariable Long adId) {
        return adImageService.getImages(adId);
    }

    @Operation(
            summary = "Get image file",
            description = "Returns the actual image file by its ID."
    )
    @GetMapping("/images/{imageId}")
    public ResponseEntity<Resource> getImage(@PathVariable Long imageId)
            throws IOException {

        AdImage image = adImageService.getImageById(imageId);

        Path path = Paths.get(image.getFilePath()).normalize();
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new ResourceNotFoundException("Image file not found");
        }

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + image.getFileName() + "\""
                )
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(resource);
    }

    @Operation(
            summary = "Delete an image",
            description = "Deletes an image belonging to an ad. Only the ad owner or an administrator can perform this operation."
    )
    @DeleteMapping("/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(@PathVariable Long imageId) {
        adImageService.deleteImage(imageId);
    }
}
