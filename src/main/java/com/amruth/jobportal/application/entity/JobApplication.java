package com.amruth.jobportal.application.entity;

import com.amruth.jobportal.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "applications") @Getter @Setter @NoArgsConstructor
public class JobApplication extends BaseEntity {
    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;
    @Column(name = "job_id", nullable = false)
    private Long jobId;
    @Column(name = "resume_id", nullable = false)
    private Long resumeId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private ApplicationStatus status = ApplicationStatus.APPLIED;
    @Column(name = "cover_letter", columnDefinition = "TEXT")
    private String coverLetter;
}
