
package com.example.findmentor.backend.ad.dto;

import java.time.LocalDateTime;

public class AdImageResponse {

    private Long id;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private String url;
    private LocalDateTime createdAt;

    public AdImageResponse(
            Long id,
            String originalFileName,
            String contentType,
            Long fileSize,
            String url,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.url = url;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public String getUrl() {
        return url;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
