package com.twiggy.genie.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @DynamicPropertySource
    static void jwtSecret(DynamicPropertyRegistry registry) {
        registry.add("JWT_SECRET", () -> "test-" + UUID.randomUUID() + "-" + UUID.randomUUID());
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    AppUserRepository appUserRepository;

    @Autowired
    UserProfileRepository userProfileRepository;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void corsPreflightAllowsRenderFrontend() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "https://twiggy-genie-1-2t5y.onrender.com")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin",
                        "https://twiggy-genie-1-2t5y.onrender.com"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void restaurantSearchRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mcpRequiresAuthenticationAndRejectsInvalidToken() throws Exception {
        mockMvc.perform(post("/mcp").contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/mcp").header("Authorization", "Bearer invalid.token")
                        .contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void genieChatRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/genie/chat").contentType("application/json")
                        .content("{\"conversationId\":\"test\",\"message\":\"hello\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void evaluationTokenCreatesFreshProfileAndToken() throws Exception {
        long before = appUserRepository.count();
        MvcResult result = mockMvc.perform(post("/api/eval/token")
                        .contentType("application/json")
                        .content("""
                                {"diet":"veg","allergens":["DAIRY"," dairy ","Gluten"],"city":"Bengaluru","budget":500}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        org.junit.jupiter.api.Assertions.assertEquals(before + 1, appUserRepository.count());
        String token = objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").isString())
                .andExpect(jsonPath("$.city").value("Bengaluru"))
                .andExpect(jsonPath("$.defaultBudget").value(500));
    }

    @Test
    void invalidDietAndBudgetAreRejected() throws Exception {
        mockMvc.perform(post("/api/eval/token")
                        .contentType("application/json")
                        .content("""
                                {"diet":"invalid","allergens":[],"city":"Bengaluru","budget":500}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/eval/token")
                        .contentType("application/json")
                        .content("""
                                {"diet":"veg","allergens":[],"city":"Bengaluru","budget":0}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateRegistrationAndIncorrectLoginAreRejected() throws Exception {
        String email = "auth-" + UUID.randomUUID() + "@example.com";
        String body = """
                {"email":"%s","password":"password123","city":"Bengaluru","address":"1 Main",
                 "diet":"veg","allergens":["Dairy"],"defaultBudget":500}
                """.formatted(email);
        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"email":"%s","password":"wrong"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedProtectedRequestIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void authMeReturnsAuthenticatedProfileWithValidJwt() throws Exception {
        String email = "me-" + UUID.randomUUID() + "@example.com";
        String token = registerAndGetToken(email);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.city").value("Bengaluru"))
                .andExpect(jsonPath("$.diet").value("VEG"))
                .andExpect(jsonPath("$.defaultBudget").value(500))
                .andExpect(jsonPath("$.allergens").isArray());
    }

    @Test
    void authMeRejectsMissingAndInvalidJwt() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void oneUserCannotAccessAnotherUsersProfile() throws Exception {
        String firstEmail = "first-" + UUID.randomUUID() + "@example.com";
        String secondEmail = "second-" + UUID.randomUUID() + "@example.com";
        String firstToken = registerAndGetToken(firstEmail);
        String secondToken = registerAndGetToken(secondEmail);

        Long secondId = appUserRepository.findByEmail(secondEmail).orElseThrow().getId();
        mockMvc.perform(get("/api/users/{id}", secondId)
                        .header("Authorization", "Bearer " + firstToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + firstToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(firstEmail));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + secondToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(secondEmail));
    }

    private String registerAndGetToken(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {"email":"%s","password":"password123","city":"Bengaluru","address":"1 Main",
                                 "diet":"veg","allergens":["Dairy"],"defaultBudget":500}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
