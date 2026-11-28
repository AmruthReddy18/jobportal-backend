package com.amruth.jobportal.job.repository;

import com.amruth.jobportal.job.entity.EmploymentType;
import com.amruth.jobportal.job.entity.Job;
import com.amruth.jobportal.job.entity.JobStatus;
import org.springframework.data.jpa.domain.Specification;

public final class JobSpecifications {
    private JobSpecifications() {}

    public static Specification<Job> publicSearch(String title, String location, EmploymentType type, String skill) {
        return (root, query, cb) -> {
            var predicates = cb.and(cb.isFalse(root.get("deleted")), cb.equal(root.get("status"), JobStatus.PUBLISHED));
            if (title != null && !title.isBlank())
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("title")), "%" + title.trim().toLowerCase() + "%"));
            if (location != null && !location.isBlank())
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%"));
            if (type != null) predicates = cb.and(predicates, cb.equal(root.get("employmentType"), type));
            if (skill != null && !skill.isBlank()) {
                var subquery = query.subquery(Long.class);
                var jobSkill = subquery.from(Job.class);
                var skills = jobSkill.join("skills");
                subquery.select(jobSkill.get("id"))
                        .where(cb.and(cb.equal(jobSkill.get("id"), root.get("id")), cb.equal(cb.lower(skills.get("name")), skill.trim().toLowerCase())));
                predicates = cb.and(predicates, cb.exists(subquery));
            }
            return predicates;
        };
    }
}
