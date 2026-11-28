package com.amruth.jobportal.application.service;

import com.amruth.jobportal.application.dto.ApplyRequest;
import com.amruth.jobportal.application.repository.ApplicationRepository;
import com.amruth.jobportal.common.exception.DuplicateResourceException;
import com.amruth.jobportal.job.entity.Job;
import com.amruth.jobportal.job.entity.JobStatus;
import com.amruth.jobportal.job.repository.JobRepository;
import com.amruth.jobportal.resume.repository.ResumeRepository;
import com.amruth.jobportal.user.entity.Role;
import com.amruth.jobportal.user.entity.User;
import com.amruth.jobportal.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {
    @Mock ApplicationRepository applicationRepository;
    @Mock JobRepository jobRepository;
    @Mock ResumeRepository resumeRepository;
    @Mock UserRepository userRepository;
    @InjectMocks ApplicationService applicationService;

    @Test
    void recruiterCannotApplyToAJob() {
        User recruiter = mock(User.class);
        when(recruiter.getRole()).thenReturn(Role.RECRUITER);
        when(userRepository.findByEmail("recruiter@example.test")).thenReturn(Optional.of(recruiter));

        assertThrows(AccessDeniedException.class,
                () -> applicationService.apply("recruiter@example.test", 20L, new ApplyRequest(5L, null)));
        verifyNoInteractions(jobRepository, resumeRepository, applicationRepository);
    }

    @Test
    void duplicateApplicationIsRejectedBeforeInsert() {
        User applicant = mock(User.class);
        when(applicant.getId()).thenReturn(9L);
        when(applicant.getRole()).thenReturn(Role.JOB_SEEKER);
        when(userRepository.findByEmail("seeker@example.test")).thenReturn(Optional.of(applicant));
        Job job = mock(Job.class);
        when(job.getStatus()).thenReturn(JobStatus.PUBLISHED);
        when(jobRepository.findByIdAndDeletedFalse(20L)).thenReturn(Optional.of(job));
        when(resumeRepository.existsByIdAndOwnerId(5L, 9L)).thenReturn(true);
        when(applicationRepository.existsByApplicantIdAndJobId(9L, 20L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> applicationService.apply("seeker@example.test", 20L, new ApplyRequest(5L, null)));
        verify(applicationRepository, never()).save(any());
    }
}
