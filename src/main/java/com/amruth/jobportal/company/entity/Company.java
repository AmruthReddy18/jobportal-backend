package com.amruth.jobportal.company.entity;

import com.amruth.jobportal.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "companies", uniqueConstraints = @UniqueConstraint(name = "uk_companies_name", columnNames = "name"))
@Getter @Setter @NoArgsConstructor
public class Company extends BaseEntity {
    @Column(nullable = false, length = 160)
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(length = 255)
    private String website;
    @Column(length = 160)
    private String location;
}
