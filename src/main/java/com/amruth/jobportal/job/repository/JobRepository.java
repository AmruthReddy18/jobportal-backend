package com.amruth.jobportal.job.repository;

import com.amruth.jobportal.job.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;

import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    Optional<Job> findByIdAndDeletedFalse(Long id);

    @Query("select j.id as jobId, s.name as skillName from Job j join j.skills s where j.id in :ids")
    List<JobSkillProjection> findSkillRowsByJobIds(@Param("ids") Collection<Long> ids);
}
