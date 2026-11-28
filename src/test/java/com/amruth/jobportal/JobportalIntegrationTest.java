package com.amruth.jobportal;

import com.amruth.jobportal.auth.dto.LoginRequest;
import com.amruth.jobportal.auth.dto.RegisterRequest;
import com.amruth.jobportal.auth.service.Authservice;
import com.amruth.jobportal.user.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class JobportalIntegrationTest {
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Autowired MockMvc mockMvc;
    @Autowired Authservice authservice;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("app.upload.dir", () -> java.nio.file.Path.of(
                System.getProperty("java.io.tmpdir"), "jobportal-test-uploads").toString());
    }

    @Test
    void flywaySchemaStartsAndJobSearchIsPublic() throws Exception {
        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void protectedProfileUsesConsistentUnauthorizedResponse() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/auth/me"));
    }

    @Test
    void wrongPasswordReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Test Candidate\",\"email\":\"candidate@example.test\",\"password\":\"safe-password-123\",\"role\":\"JOB_SEEKER\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"candidate@example.test\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void recruiterAndSeekerCanCompleteJobAndApplicationFlow() throws Exception {
        authservice.register(new RegisterRequest("Test Recruiter", "recruiter-flow@example.test",
                "recruiter-password-123", Role.JOB_SEEKER));
        String recruiterToken = authservice.login(new LoginRequest("recruiter-flow@example.test",
                "recruiter-password-123")).accessToken();

        mockMvc.perform(post("/api/companies")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Recruiter Flow Company\",\"location\":\"Remote\"}"))
                .andExpect(status().isCreated());

        recruiterToken = authservice.login(new LoginRequest("recruiter-flow@example.test",
                "recruiter-password-123")).accessToken();
        var jobResult = mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Java Engineer\",\"description\":\"Build APIs\",\"location\":\"Remote\",\"employmentType\":\"FULL_TIME\",\"status\":\"PUBLISHED\",\"salaryMin\":80000,\"salaryMax\":120000,\"skills\":[\"Java\",\"Spring\"]}"))
                .andExpect(status().isCreated())
                .andReturn();
        Number jobId = JsonPath.read(jobResult.getResponse().getContentAsString(), "$.data.id");

        authservice.register(new RegisterRequest("Test Seeker", "seeker-flow@example.test",
                "seeker-password-123", Role.JOB_SEEKER));
        String seekerToken = authservice.login(new LoginRequest("seeker-flow@example.test",
                "seeker-password-123")).accessToken();
        byte[] pdf = "%PDF-1.4\nTest resume\n%%EOF".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        MockMultipartFile resumeFile = new MockMultipartFile("file", "candidate.pdf", "application/pdf", pdf);
        var resumeResult = mockMvc.perform(multipart("/api/resumes")
                        .file(resumeFile)
                        .header("Authorization", "Bearer " + seekerToken))
                .andExpect(status().isCreated())
                .andReturn();
        Number resumeId = JsonPath.read(resumeResult.getResponse().getContentAsString(), "$.data.id");

        mockMvc.perform(post("/api/jobs/" + jobId + "/applications")
                        .header("Authorization", "Bearer " + seekerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeId\":" + resumeId + ",\"coverLetter\":\"I am interested\"}"))
                .andExpect(status().isCreated());

        var applicantResult = mockMvc.perform(get("/api/jobs/" + jobId + "/applications")
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].status").value("APPLIED"))
                .andReturn();
        Number applicationId = JsonPath.read(applicantResult.getResponse().getContentAsString(), "$.data.content[0].id");

        mockMvc.perform(patch("/api/applications/" + applicationId + "/status")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_REVIEW\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_REVIEW"));

        mockMvc.perform(get("/api/resumes/" + resumeId + "/download")
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
    }
}
