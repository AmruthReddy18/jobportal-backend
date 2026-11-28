package com.amruth.jobportal.job.entity;

import com.amruth.jobportal.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "skills") @Getter @Setter @NoArgsConstructor
public class Skill extends BaseEntity {
    @Column(nullable = false, unique = true, length = 80)
    private String name;
}
