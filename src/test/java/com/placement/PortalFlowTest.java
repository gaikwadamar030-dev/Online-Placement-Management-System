package com.placement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;

import org.apache.pdfbox.pdmodel.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:placement;DB_CLOSE_DELAY=-1",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "app.admin-password=TestAdminPass123!",
            "app.admin-email=admin@example.test",
            "app.seed-demo=false",
            "app.upload-dir=target/test-uploads",
            "spring.ai.model.chat=none"
        })
@AutoConfigureMockMvc
class PortalFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    String login(String email, String password, String role) throws Exception {
        String body =
                mvc.perform(
                                post("/api/auth/login")
                                        .contentType("application/json")
                                        .content(
                                                json.writeValueAsString(
                                                        Map.of(
                                                                "email",
                                                                email,
                                                                "password",
                                                                password,
                                                                "role",
                                                                role))))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    @Test
    void workflow() throws Exception {
        String p = "TestingPass123";
        mvc.perform(
                        post("/api/auth/register")
                                .contentType("application/json")
                                .content(
                                        json.writeValueAsString(
                                                Map.of(
                                                        "name",
                                                        "Student",
                                                        "email",
                                                        "student@example.test",
                                                        "password",
                                                        p,
                                                        "role",
                                                        "STUDENT"))))
                .andExpect(status().isOk());
        mvc.perform(
                        post("/api/auth/register")
                                .contentType("application/json")
                                .content(
                                        json.writeValueAsString(
                                                Map.of(
                                                        "name",
                                                        "Company",
                                                        "email",
                                                        "company@example.test",
                                                        "password",
                                                        p,
                                                        "role",
                                                        "COMPANY"))))
                .andExpect(status().isOk());
        String admin = login("admin@example.test", "TestAdminPass123!", "ADMIN"),
                student = login("student@example.test", p, "STUDENT");
        JsonNode data =
                json.readTree(
                        mvc.perform(get("/api/data").header("Authorization", admin))
                                .andExpect(status().isOk())
                                .andReturn()
                                .getResponse()
                                .getContentAsString());
        long companyId = 0;
        for (JsonNode u : data.get("users"))
            if (u.get("role").asText().equals("COMPANY")) companyId = u.get("id").asLong();
        mvc.perform(
                        patch("/api/admin/users/" + companyId)
                                .header("Authorization", admin)
                                .contentType("application/json")
                                .content("{\"approved\":true}"))
                .andExpect(status().isOk());
        String company = login("company@example.test", p, "COMPANY");
        String job =
                "{\"title\":\"Java"
                    + " Developer\",\"location\":\"Pune\",\"skills\":\"Java\",\"salary\":\"Demo\",\"type\":\"Full"
                    + " Time\",\"description\":\"Example\",\"minCgpa\":6}";
        mvc.perform(
                        post("/api/jobs")
                                .header("Authorization", student)
                                .contentType("application/json")
                                .content(job))
                .andExpect(status().isForbidden());
        long jobId =
                json.readTree(
                                mvc.perform(
                                                post("/api/jobs")
                                                        .header("Authorization", company)
                                                        .contentType("application/json")
                                                        .content(job))
                                        .andExpect(status().isOk())
                                        .andReturn()
                                        .getResponse()
                                        .getContentAsString())
                        .get("id")
                        .asLong();
        mvc.perform(
                        put("/api/profile")
                                .header("Authorization", student)
                                .contentType("application/json")
                                .content(
                                        "{\"name\":\"Student\",\"cgpa\":8,\"graduationYear\":2027}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/jobs/" + jobId + "/apply").header("Authorization", student))
                .andExpect(status().isBadRequest());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PDDocument pdf = new PDDocument()) {
            pdf.addPage(new PDPage());
            pdf.save(bytes);
        }
        mvc.perform(
                        multipart("/api/resume")
                                .file(
                                        new MockMultipartFile(
                                                "file",
                                                "demo.pdf",
                                                "application/pdf",
                                                bytes.toByteArray()))
                                .header("Authorization", student))
                .andExpect(status().isOk());
        long appId =
                json.readTree(
                                mvc.perform(
                                                post("/api/jobs/" + jobId + "/apply")
                                                        .header("Authorization", student))
                                        .andExpect(status().isOk())
                                        .andReturn()
                                        .getResponse()
                                        .getContentAsString())
                        .get("id")
                        .asLong();
        mvc.perform(post("/api/jobs/" + jobId + "/apply").header("Authorization", student))
                .andExpect(status().isConflict());
        mvc.perform(
                        patch("/api/applications/" + appId)
                                .header("Authorization", company)
                                .contentType("application/json")
                                .content("{\"status\":\"Shortlisted\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/data").header("Authorization", student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applications[0].status").value("Shortlisted"));
    }
}
