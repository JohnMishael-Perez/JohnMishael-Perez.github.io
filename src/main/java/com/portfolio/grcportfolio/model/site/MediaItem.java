package com.portfolio.grcportfolio.model.site;

/** One uploaded image in the Media Library (entry in media.json). */
public class MediaItem {

    private String id;
    private String fileName;
    private String originalName;
    private String contentType;
    private String extension;
    private Integer width;
    private Integer height;
    private long sizeBytes;
    private String uploadedAt;
    private String alt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }

    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }

    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }

    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }

    public String getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(String uploadedAt) { this.uploadedAt = uploadedAt; }

    public String getAlt() { return alt; }
    public void setAlt(String alt) { this.alt = alt; }
}
