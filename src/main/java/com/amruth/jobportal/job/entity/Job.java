package com.amruth.jobportal.job.entity;

import com.amruth.jobportal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity @Table(name = "jobs") @Getter @Setter @NoArgsConstructor
public class Job extends BaseEntity {
    @Column(nullable = false, length = 180)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false, length = 160)
    private String location;
    @Enumerated(EnumType.STRING) @Column(name = "employment_type", nullable = false, length = 32)
    private EmploymentType employmentType;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private JobStatus status = JobStatus.DRAFT;
    @Column(name = "salary_min", precision = 12, scale = 2)
    private BigDecimal salaryMin;
    @Column(name = "salary_max", precision = 12, scale = 2)
    private BigDecimal salaryMax;
    @Column(name = "company_id", nullable = false)
    private Long companyId;
    @Column(name = "recruiter_id", nullable = false)
    private Long recruiterId;
    @Column(nullable = false)
    private boolean deleted;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "job_skills",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills = new LinkedHashSet<>();
}
