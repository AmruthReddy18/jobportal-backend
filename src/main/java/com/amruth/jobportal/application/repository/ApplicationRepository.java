package com.amruth.jobportal.application.repository;

import com.amruth.jobportal.application.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByApplicantIdAndJobId(Long applicantId, Long jobId);
    boolean existsByResumeId(Long resumeId);
    Page<JobApplication> findAllByApplicantId(Long applicantId, Pageable pageable);
    Page<JobApplication> findAllByJobId(Long jobId, Pageable pageable);
    java.util.Optional<JobApplication> findByIdAndApplicantId(Long id, Long applicantId);
    java.util.Optional<JobApplication> findByIdAndJobId(Long id, Long jobId);

    @Query(value = "SELECT COUNT(*) FROM applications a JOIN jobs j ON j.id = a.job_id WHERE a.resume_id = :resumeId AND j.recruiter_id = :recruiterId", nativeQuery = true)
    long countRecruiterResumeLinks(@Param("resumeId") Long resumeId, @Param("recruiterId") Long recruiterId);
}
