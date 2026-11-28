package com.amruth.jobportal.application.service;

import com.amruth.jobportal.application.dto.ApplicationResponse;
import com.amruth.jobportal.application.dto.ApplyRequest;
import com.amruth.jobportal.application.entity.ApplicationStatus;
import com.amruth.jobportal.application.entity.JobApplication;
import com.amruth.jobportal.application.repository.ApplicationRepository;
import com.amruth.jobportal.common.exception.DuplicateResourceException;
import com.amruth.jobportal.common.exception.ResourceNotFoundException;
import com.amruth.jobportal.job.entity.Job;
import com.amruth.jobportal.job.entity.JobStatus;
import com.amruth.jobportal.job.repository.JobRepository;
import com.amruth.jobportal.resume.repository.ResumeRepository;
import com.amruth.jobportal.user.entity.Role;
import com.amruth.jobportal.user.entity.User;
import com.amruth.jobportal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApplicationResponse apply(String email, Long jobId, ApplyRequest request) {
        User applicant = requireUser(email, Role.JOB_SEEKER);
        Job job = jobRepository.findByIdAndDeletedFalse(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (job.getStatus() != JobStatus.PUBLISHED) throw new IllegalArgumentException("Applications are accepted only for published jobs");
        if (!resumeRepository.existsByIdAndOwnerId(request.resumeId(), applicant.getId()))
            throw new ResourceNotFoundException("Resume not found for this account");
        if (applicationRepository.existsByApplicantIdAndJobId(applicant.getId(), jobId))
            throw new DuplicateResourceException("You have already applied to this job");
        JobApplication application = new JobApplication();
        application.setApplicantId(applicant.getId());
        application.setJobId(jobId);
        application.setResumeId(request.resumeId());
        application.setCoverLetter(request.coverLetter() == null ? null : request.coverLetter().trim());
        try {
            return response(applicationRepository.saveAndFlush(application), Map.of(jobId, job.getTitle()), Map.of(applicant.getId(), applicant));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("You have already applied to this job");
        }
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> mine(String email, Pageable pageable) {
        User applicant = requireUser(email, Role.JOB_SEEKER);
        return mapPage(applicationRepository.findAllByApplicantId(applicant.getId(), pageable));
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> applicants(String email, Long jobId, Pageable pageable) {
        User recruiter = requireUser(email, Role.RECRUITER);
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!Objects.equals(job.getRecruiterId(), recruiter.getId())) throw new AccessDeniedException("You do not own this job");
        return mapPage(applicationRepository.findAllByJobId(jobId, pageable));
    }

    @Transactional
    public ApplicationResponse updateStatus(String email, Long applicationId, ApplicationStatus next) {
        User recruiter = requireUser(email, Role.RECRUITER);
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        Job job = jobRepository.findById(application.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!Objects.equals(job.getRecruiterId(), recruiter.getId())) throw new AccessDeniedException("You do not own this application");
        if (!allowedRecruiterTransition(application.getStatus(), next))
            throw new IllegalArgumentException("Invalid application status transition");
        application.setStatus(next);
        User applicant = userRepository.findById(application.getApplicantId())
                .orElseThrow(() -> new ResourceNotFoundException("Applicant not found"));
        return response(application, Map.of(job.getId(), job.getTitle()), Map.of(applicant.getId(), applicant));
    }

    @Transactional
    public void withdraw(String email, Long applicationId) {
        User applicant = requireUser(email, Role.JOB_SEEKER);
        JobApplication application = applicationRepository.findByIdAndApplicantId(applicationId, applicant.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (Set.of(ApplicationStatus.HIRED, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN).contains(application.getStatus()))
            throw new IllegalArgumentException("This application cannot be withdrawn in its current status");
        application.setStatus(ApplicationStatus.WITHDRAWN);
    }

    private boolean allowedRecruiterTransition(ApplicationStatus current, ApplicationStatus next) {
        return switch (current) {
            case APPLIED -> Set.of(ApplicationStatus.IN_REVIEW, ApplicationStatus.REJECTED).contains(next);
            case IN_REVIEW -> Set.of(ApplicationStatus.INTERVIEW, ApplicationStatus.REJECTED).contains(next);
            case INTERVIEW -> Set.of(ApplicationStatus.OFFERED, ApplicationStatus.REJECTED).contains(next);
            case OFFERED -> Set.of(ApplicationStatus.HIRED, ApplicationStatus.REJECTED).contains(next);
            default -> false;
        };
    }

    private Page<ApplicationResponse> mapPage(Page<JobApplication> page) {
        if (page.isEmpty()) return page.map(a -> null);
        Map<Long, String> titles = jobRepository.findAllById(page.getContent().stream().map(JobApplication::getJobId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Job::getId, Job::getTitle));
        Map<Long, User> users = userRepository.findAllById(page.getContent().stream().map(JobApplication::getApplicantId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, u -> u));
        return page.map(a -> response(a, titles, users));
    }
    private ApplicationResponse response(JobApplication a, Map<Long, String> titles, Map<Long, User> users) {
        User applicant = users.get(a.getApplicantId());
        return new ApplicationResponse(a.getId(), a.getJobId(), titles.get(a.getJobId()), a.getApplicantId(),
                applicant == null ? null : applicant.getFullName(), applicant == null ? null : applicant.getEmail(),
                a.getResumeId(), a.getStatus(), a.getCoverLetter(), a.getCreatedAt());
    }
    private User requireUser(String email, Role role) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != role) throw new AccessDeniedException("This action is not available to your account role");
        return user;
    }
}
