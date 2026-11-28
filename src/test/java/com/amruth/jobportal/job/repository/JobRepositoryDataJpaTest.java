package com.amruth.jobportal.job.repository;

import com.amruth.jobportal.company.entity.Company;
import com.amruth.jobportal.company.repository.CompanyRepository;
import com.amruth.jobportal.config.JpaAuditingConfig;
import com.amruth.jobportal.job.entity.EmploymentType;
import com.amruth.jobportal.job.entity.Job;
import com.amruth.jobportal.job.entity.JobStatus;
import com.amruth.jobportal.job.entity.Skill;
import com.amruth.jobportal.user.entity.Role;
import com.amruth.jobportal.user.entity.User;
import com.amruth.jobportal.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaAuditingConfig.class)
@Testcontainers(disabledWithoutDocker = true)
class JobRepositoryDataJpaTest {
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Autowired JobRepository jobRepository;
    @Autowired SkillRepository skillRepository;
    @Autowired CompanyRepository companyRepository;
    @Autowired UserRepository userRepository;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @Test
    void publishedJobSearchCombinesFiltersAndSkillLink() {
        Company company = new Company();
        company.setName("Test Systems");
        company = companyRepository.saveAndFlush(company);

        User recruiter = new User();
        recruiter.setFullName("Test Recruiter");
        recruiter.setEmail("recruiter@example.test");
        recruiter.setPasswordHash("encoded");
        recruiter.setRole(Role.RECRUITER);
        recruiter.setCompany(company);
        recruiter = userRepository.saveAndFlush(recruiter);

        Skill skill = new Skill();
        skill.setName("java");
        skill = skillRepository.saveAndFlush(skill);

        Job job = new Job();
        job.setTitle("Java Backend Engineer");
        job.setDescription("Build REST services");
        job.setLocation("Remote");
        job.setEmploymentType(EmploymentType.FULL_TIME);
        job.setStatus(JobStatus.PUBLISHED);
        job.setCompanyId(company.getId());
        job.setRecruiterId(recruiter.getId());
        job.setSkills(Set.of(skill));
        jobRepository.saveAndFlush(job);

        var results = jobRepository.findAll(
                JobSpecifications.publicSearch("java", "remote", EmploymentType.FULL_TIME, "JAVA"),
                PageRequest.of(0, 10));

        assertEquals(1, results.getTotalElements());
        assertEquals("Java Backend Engineer", results.getContent().getFirst().getTitle());
    }
}
