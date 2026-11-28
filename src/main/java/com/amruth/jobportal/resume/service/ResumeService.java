package com.amruth.jobportal.resume.service;

import com.amruth.jobportal.application.repository.ApplicationRepository;
import com.amruth.jobportal.common.exception.ResourceNotFoundException;
import com.amruth.jobportal.config.UploadProperties;
import com.amruth.jobportal.resume.dto.ResumeResponse;
import com.amruth.jobportal.resume.entity.Resume;
import com.amruth.jobportal.resume.repository.ResumeRepository;
import com.amruth.jobportal.user.entity.Role;
import com.amruth.jobportal.user.entity.User;
import com.amruth.jobportal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class ResumeService {
    private static final String PDF_TYPE = "application/pdf";
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final UploadProperties properties;

    @Transactional
    public ResumeResponse upload(String email, MultipartFile file) throws IOException {
        User owner = user(email);
        if (owner.getRole() != Role.JOB_SEEKER) throw new AccessDeniedException("Only job seekers can upload resumes");
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Choose a non-empty PDF file");
        long maxBytes = Math.multiplyExact((long) properties.maxSizeMb(), 1024L * 1024L);
        if (file.getSize() > maxBytes) throw new IllegalArgumentException("Resume exceeds the configured size limit");
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename());
        if (original.contains("..") || !original.toLowerCase().endsWith(".pdf"))
            throw new IllegalArgumentException("Only PDF resumes are accepted");
        byte[] bytes = file.getBytes();
        if (bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F' || bytes[4] != '-')
            throw new IllegalArgumentException("The uploaded file is not a valid PDF");

        Path root = Path.of(properties.dir()).toAbsolutePath().normalize();
        Files.createDirectories(root);
        String storageName = UUID.randomUUID() + ".pdf";
        Path destination = root.resolve(storageName).normalize();
        if (!destination.startsWith(root)) throw new IllegalArgumentException("Invalid storage path");
        Files.write(destination, bytes);

        Resume resume = new Resume();
        resume.setOwnerId(owner.getId());
        resume.setOriginalFilename(Path.of(original).getFileName().toString());
        resume.setStorageFilename(storageName);
        resume.setContentType(PDF_TYPE);
        resume.setSizeBytes(bytes.length);
        return response(resumeRepository.save(resume));
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> list(String email) {
        User owner = user(email);
        return resumeRepository.findAllByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public Download download(String email, Long resumeId) {
        User requester = user(email);
        Resume resume = resumeRepository.findById(resumeId).orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        boolean owner = resume.getOwnerId().equals(requester.getId());
        boolean recruiterOnApplication = requester.getRole() == Role.RECRUITER
                && applicationRepository.countRecruiterResumeLinks(resumeId, requester.getId()) > 0;
        if (!owner && !recruiterOnApplication) throw new AccessDeniedException("You cannot access this resume");
        Path root = Path.of(properties.dir()).toAbsolutePath().normalize();
        Path file = root.resolve(resume.getStorageFilename()).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) throw new ResourceNotFoundException("Resume file not found");
        return new Download(new FileSystemResource(file), resume.getOriginalFilename(), resume.getContentType(), resume.getSizeBytes());
    }

    @Transactional
    public void delete(String email, Long resumeId) {
        User owner = user(email);
        Resume resume = resumeRepository.findByIdAndOwnerId(resumeId, owner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        if (applicationRepository.existsByResumeId(resumeId))
            throw new IllegalArgumentException("A resume used by an application cannot be deleted");
        resumeRepository.delete(resume);
        try { Files.deleteIfExists(Path.of(properties.dir()).toAbsolutePath().normalize().resolve(resume.getStorageFilename())); }
        catch (IOException ex) { throw new IllegalStateException("Could not delete the resume file", ex); }
    }

    private User user(String email) { return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found")); }
    private ResumeResponse response(Resume r) { return new ResumeResponse(r.getId(), r.getOriginalFilename(), r.getContentType(), r.getSizeBytes(), r.getCreatedAt()); }

    public record Download(Resource resource, String filename, String contentType, long size) {}
}
