package com.amruth.jobportal.company.controller;

import com.amruth.jobportal.common.response.APIresponse;
import com.amruth.jobportal.company.dto.CompanyRequest;
import com.amruth.jobportal.company.dto.CompanyResponse;
import com.amruth.jobportal.company.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController @RequestMapping("/api/companies") @RequiredArgsConstructor
public class CompanyController {
    private final CompanyService companyService;

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<APIresponse<CompanyResponse>> create(@AuthenticationPrincipal UserDetails user, @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(APIresponse.success("Company created", companyService.create(user.getUsername(), request)));
    }
    @GetMapping("/{id}")
    public APIresponse<CompanyResponse> get(@PathVariable Long id) { return APIresponse.success(companyService.get(id)); }
    @GetMapping("/me") @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    public APIresponse<CompanyResponse> mine(@AuthenticationPrincipal UserDetails user) { return APIresponse.success(companyService.mine(user.getUsername())); }
    @PutMapping("/me") @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    public APIresponse<CompanyResponse> update(@AuthenticationPrincipal UserDetails user, @Valid @RequestBody CompanyRequest request) { return APIresponse.success("Company updated", companyService.update(user.getUsername(), request)); }
    @DeleteMapping("/me") @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails user) { companyService.delete(user.getUsername()); return ResponseEntity.noContent().build(); }
}
