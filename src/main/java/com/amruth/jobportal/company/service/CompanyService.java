package com.amruth.jobportal.company.service;

import com.amruth.jobportal.common.exception.DuplicateResourceException;
import com.amruth.jobportal.common.exception.ResourceNotFoundException;
import com.amruth.jobportal.company.dto.CompanyRequest;
import com.amruth.jobportal.company.dto.CompanyResponse;
import com.amruth.jobportal.company.entity.Company;
import com.amruth.jobportal.company.repository.CompanyRepository;
import com.amruth.jobportal.user.entity.Role;
import com.amruth.jobportal.user.entity.User;
import com.amruth.jobportal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class CompanyService {
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    @Transactional
    public CompanyResponse create(String email, CompanyRequest request) {
        User recruiter = user(email);
        if (recruiter.getCompany() != null)
            throw new DuplicateResourceException("This account already has a company profile");
        String name = request.name().trim();
        if (companyRepository.existsByNameIgnoreCase(name))
            throw new DuplicateResourceException("A company with this name already exists");
        Company company = new Company();
        apply(company, request);
        company = companyRepository.save(company);
        recruiter.setCompany(company);
        recruiter.setRole(Role.RECRUITER);
        return response(company);
    }

    @Transactional(readOnly = true)
    public CompanyResponse get(Long id) { return response(companyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Company not found"))); }

    @Transactional
    public CompanyResponse update(String email, CompanyRequest request) {
        User recruiter = user(email);
        Company company = requireOwnedCompany(recruiter);
        String name = request.name().trim();
        if (!company.getName().equalsIgnoreCase(name) && companyRepository.existsByNameIgnoreCase(name))
            throw new DuplicateResourceException("A company with this name already exists");
        apply(company, request);
        return response(company);
    }

    @Transactional
    public void delete(String email) {
        User recruiter = user(email);
        Company company = requireOwnedCompany(recruiter);
        recruiter.setCompany(null);
        recruiter.setRole(Role.JOB_SEEKER);
        companyRepository.delete(company);
    }

    @Transactional(readOnly = true)
    public CompanyResponse mine(String email) { return response(requireOwnedCompany(user(email))); }

    private User user(String email) { return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found")); }
    private Company requireOwnedCompany(User user) {
        if (user.getCompany() == null) throw new ResourceNotFoundException("Company profile not found");
        return companyRepository.findById(user.getCompany().getId()).orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }
    private void apply(Company company, CompanyRequest request) {
        company.setName(request.name().trim());
        company.setDescription(request.description() == null ? null : request.description().trim());
        company.setWebsite(request.website() == null ? null : request.website().trim());
        company.setLocation(request.location() == null ? null : request.location().trim());
    }
    private CompanyResponse response(Company c) { return new CompanyResponse(c.getId(), c.getName(), c.getDescription(), c.getWebsite(), c.getLocation()); }
}
