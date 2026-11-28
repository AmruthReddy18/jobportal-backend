package com.amruth.jobportal.resume.entity;

import com.amruth.jobportal.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "resumes") @Getter @Setter @NoArgsConstructor
public class Resume extends BaseEntity {
    @Column(name = "owner_id", nullable = false)
    private Long ownerId;
    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;
    @Column(name = "storage_filename", nullable = false, unique = true, length = 255)
    private String storageFilename;
    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;
    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;
}
