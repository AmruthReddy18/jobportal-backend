package com.amruth.jobportal.job.service;

import com.amruth.jobportal.common.exception.ResourceNotFoundException;
import com.amruth.jobportal.company.entity.Company;
import com.amruth.jobportal.company.repository.CompanyRepository;
import com.amruth.jobportal.job.dto.JobRequest;
import com.amruth.jobportal.job.dto.JobResponse;
import com.amruth.jobportal.job.entity.EmploymentType;
import com.amruth.jobportal.job.entity.Job;
import com.amruth.jobportal.job.entity.JobStatus;
import com.amruth.jobportal.job.entity.Skill;
import com.amruth.jobportal.job.repository.JobRepository;
import com.amruth.jobportal.job.repository.JobSkillProjection;
import com.amruth.jobportal.job.repository.JobSpecifications;
import com.amruth.jobportal.job.repository.SkillRepository;
import com.amruth.jobportal.user.entity.Role;
import com.amruth.jobportal.user.entity.User;
import com.amruth.jobportal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class JobService {
    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    @Transactional
    public JobResponse create(String email, JobRequest request) {
        User recruiter = requireRecruiter(email);
        Job job = new Job();
        job.setRecruiterId(recruiter.getId());
        job.setCompanyId(recruiter.getCompany().getId());
        apply(job, request);
        return response(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> search(String title, String location, EmploymentType type, String skill, Pageable pageable) {
        Page<Job> page = jobRepository.findAll(JobSpecifications.publicSearch(title, location, type, skill), pageable);
        if (page.isEmpty()) return page.map(j -> null);
        Map<Long, String> companyNames = companyRepository.findAllById(page.getContent().stream().map(Job::getCompanyId).toList())
                .stream().collect(Collectors.toMap(Company::getId, Company::getName));
        Map<Long, Set<String>> skillNames = skillNames(page.getContent());
        return page.map(job -> response(job, companyNames.get(job.getCompanyId()), skillNames.getOrDefault(job.getId(), Set.of())));
    }

    @Transactional(readOnly = true)
    public JobResponse get(Long id) {
        Job job = jobRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (job.getStatus() != JobStatus.PUBLISHED) throw new ResourceNotFoundException("Job not found");
        Company company = companyRepository.findById(job.getCompanyId()).orElse(null);
        return response(job, company == null ? null : company.getName(), skillNames(List.of(job)).getOrDefault(job.getId(), Set.of()));
    }

    @Transactional
    public JobResponse update(String email, Long id, JobRequest request) {
        User recruiter = requireRecruiter(email);
        Job job = ownedJob(recruiter, id);
        apply(job, request);
        return response(job);
    }

    @Transactional
    public void delete(String email, Long id) {
        User recruiter = requireRecruiter(email);
        Job job = ownedJob(recruiter, id);
        job.setDeleted(true);
        job.setStatus(JobStatus.CLOSED);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> mine(String email, Pageable pageable) {
        User recruiter = requireRecruiter(email);
        Page<Job> page = jobRepository.findAll((root, query, cb) -> cb.and(
                cb.equal(root.get("recruiterId"), recruiter.getId()), cb.isFalse(root.get("deleted"))), pageable);
        if (page.isEmpty()) return page.map(j -> null);
        Map<Long, String> companyNames = companyRepository.findAllById(page.getContent().stream().map(Job::getCompanyId).toList())
                .stream().collect(Collectors.toMap(Company::getId, Company::getName));
        Map<Long, Set<String>> skillNames = skillNames(page.getContent());
        return page.map(job -> response(job, companyNames.get(job.getCompanyId()), skillNames.getOrDefault(job.getId(), Set.of())));
    }

    private User requireRecruiter(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != Role.RECRUITER || user.getCompany() == null)
            throw new AccessDeniedException("A company recruiter account is required");
        return user;
    }
    private Job ownedJob(User recruiter, Long id) {
        Job job = jobRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!Objects.equals(job.getRecruiterId(), recruiter.getId())) throw new AccessDeniedException("You do not own this job");
        return job;
    }
    private void apply(Job job, JobRequest request) {
        if (request.salaryMin() != null && request.salaryMax() != null && request.salaryMin().compareTo(request.salaryMax()) > 0)
            throw new IllegalArgumentException("Minimum salary cannot exceed maximum salary");
        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setLocation(request.location().trim());
        job.setEmploymentType(request.employmentType());
        job.setStatus(request.status());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setSkills(resolveSkills(request.skills()));
    }
    private Set<Skill> resolveSkills(Set<String> rawNames) {
        if (rawNames == null || rawNames.isEmpty()) return new LinkedHashSet<>();
        Set<String> names = rawNames.stream().filter(Objects::nonNull).map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isBlank()).collect(Collectors.toCollection(TreeSet::new));
        List<Skill> existing = skillRepository.findByNameIn(names);
        Set<String> existingNames = existing.stream().map(Skill::getName).collect(Collectors.toSet());
        List<Skill> missing = names.stream().filter(n -> !existingNames.contains(n)).map(n -> { Skill s = new Skill(); s.setName(n); return s; }).toList();
        existing.addAll(skillRepository.saveAll(missing));
        return new LinkedHashSet<>(existing);
    }
    private Map<Long, Set<String>> skillNames(List<Job> jobs) {
        List<Long> ids = jobs.stream().map(Job::getId).toList();
        if (ids.isEmpty()) return Map.of();
        Map<Long, Set<String>> result = new HashMap<>();
        for (JobSkillProjection row : jobRepository.findSkillRowsByJobIds(ids))
            result.computeIfAbsent(row.getJobId(), ignored -> new TreeSet<>()).add(row.getSkillName());
        return result;
    }
    private JobResponse response(Job job) {
        Company company = companyRepository.findById(job.getCompanyId()).orElse(null);
        return response(job, company == null ? null : company.getName(), skillNames(List.of(job)).getOrDefault(job.getId(), Set.of()));
    }
    private JobResponse response(Job job, String companyName, Set<String> skills) {
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(), job.getLocation(), job.getEmploymentType(),
                job.getStatus(), job.getSalaryMin(), job.getSalaryMax(), job.getCompanyId(), companyName,
                job.getRecruiterId(), skills, job.getCreatedAt());
    }
}
