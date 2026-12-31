package com.planxtour;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.planxtour.entity.Destination;
import com.planxtour.entity.GuideProfile;
import com.planxtour.entity.QuizQuestion;
import com.planxtour.repository.DestinationRepository;
import com.planxtour.repository.GuideProfileRepository;
import com.planxtour.repository.QuizQuestionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlanXTourIntegrationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired DestinationRepository destRepo;
    @Autowired GuideProfileRepository guideRepo;
    @Autowired QuizQuestionRepository quizQRepo;

    private MockHttpSession login(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
            .andExpect(status().isOk())
            .andReturn();
        return (MockHttpSession) res.getRequest().getSession(false);
    }

    @Test
    void testSeedCoversAll28StatesAnd8UTs() throws Exception {
        MvcResult res = mockMvc.perform(get("/api/public/stats"))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(json.get("states").asInt()).isEqualTo(28);
        assertThat(json.get("unionTerritories").asInt()).isEqualTo(8);
        assertThat(json.get("destinations").asInt()).isGreaterThanOrEqualTo(72);
    }

    @Test
    void testRegistrationAndLoginAndRolePermissions() throws Exception {
        String email = "newtourist_" + UUID.randomUUID().toString().substring(0, 6) + "@test.local";
        MvcResult reg = mockMvc.perform(post("/api/auth/register/tourist")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "fullName", "Test Traveler",
                    "email", email,
                    "password", "Pass@123",
                    "phone", "9999900000"
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.role").value("ROLE_TOURIST"))
            .andReturn();

        MockHttpSession touristSession = (MockHttpSession) reg.getRequest().getSession(false);

        // Tourist denied from Admin and Guide endpoints
        mockMvc.perform(get("/api/admin/dashboard").session(touristSession))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/guide/dashboard").session(touristSession))
            .andExpect(status().isForbidden());

        // Anonymous denied from protected endpoints
        mockMvc.perform(get("/api/admin/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/tourist/dashboard")).andExpect(status().isUnauthorized());

        // Admin allowed on admin dashboard
        MockHttpSession adminSession = login("admin@planxtour.local", "Admin@123");
        mockMvc.perform(get("/api/admin/dashboard").session(adminSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.stats.statesCovered").value(28))
            .andExpect(jsonPath("$.stats.utsCovered").value(8));
    }

    @Test
    void testQuizScoringAndGuideApprovalFlow() throws Exception {
        Destination jaipur = destRepo.findByNameIgnoreCaseAndStateOrUtIgnoreCase("Jaipur", "Rajasthan").orElseThrow();
        String gEmail = "quizguide_" + UUID.randomUUID().toString().substring(0, 6) + "@test.local";
        MvcResult reg = mockMvc.perform(post("/api/auth/register/guide")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "fullName", "Quiz Test Guide",
                    "email", gEmail,
                    "password", "Guide@123",
                    "destinationIds", List.of(jaipur.getId()),
                    "languages", List.of("English", "Hindi"),
                    "specializations", List.of("Heritage")
                ))))
            .andExpect(status().isCreated())
            .andReturn();

        MockHttpSession guideSession = (MockHttpSession) reg.getRequest().getSession(false);
        Long guideId = objectMapper.readTree(reg.getResponse().getContentAsString()).get("guideProfileId").asLong();

        // Guide GET quiz must NOT leak correctOption
        MvcResult quizGet = mockMvc.perform(get("/api/guide/quizzes/" + jaipur.getId()).session(guideSession))
            .andExpect(status().isOk())
            .andReturn();
        assertThat(quizGet.getResponse().getContentAsString()).doesNotContain("correctOption");

        List<QuizQuestion> questions = quizQRepo.findByDestinationIdAndActiveTrueOrderByIdAsc(jaipur.getId());
        assertThat(questions.size()).isBetween(10, 15);

        // Submit low score (<80%) -> FAIL
        Map<String, String> wrongAnswers = new HashMap<>();
        for (QuizQuestion q : questions) {
            wrongAnswers.put(String.valueOf(q.getId()), "A".equals(q.getCorrectOption()) ? "B" : "A");
        }
        mockMvc.perform(post("/api/guide/quizzes/submit").session(guideSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("destinationId", jaipur.getId(), "answers", wrongAnswers))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.passed").value(false));

        // Submit 10/12 (83.33%) -> PASS
        Map<String, String> passAnswers = new HashMap<>();
        for (int i = 0; i < questions.size(); i++) {
            QuizQuestion q = questions.get(i);
            passAnswers.put(String.valueOf(q.getId()), i < 10 ? q.getCorrectOption() : ("A".equals(q.getCorrectOption()) ? "B" : "A"));
        }
        mockMvc.perform(post("/api/guide/quizzes/submit").session(guideSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("destinationId", jaipur.getId(), "answers", passAnswers))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.passed").value(true));

        // Guide still PENDING cannot be booked until Admin approves
        MockHttpSession touristSession = login("tourist@planxtour.local", "Tourist@123");
        mockMvc.perform(post("/api/tourist/bookings").session(touristSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "guideId", guideId,
                    "destinationId", jaipur.getId(),
                    "startDate", LocalDate.now().plusDays(10).toString(),
                    "endDate", LocalDate.now().plusDays(11).toString(),
                    "rateType", "FULL_DAY",
                    "groupSize", 2
                ))))
            .andExpect(status().isBadRequest());

        // Admin approves guide
        MockHttpSession adminSession = login("admin@planxtour.local", "Admin@123");
        mockMvc.perform(put("/api/admin/guides/" + guideId + "/review").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("identityVerified", true, "approvalStatus", "APPROVED"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.approvalStatus").value("APPROVED"));

        // Verify guide is NOT allowed to download someone else's identity document
        GuideProfile otherGuide = guideRepo.findByApprovalStatus("APPROVED").stream()
            .filter(g -> !g.getId().equals(guideId)).findFirst().orElseThrow();
        mockMvc.perform(get("/api/files/identity/" + otherGuide.getId()).session(guideSession))
            .andExpect(status().isForbidden());
    }

    @Test
    void testAvailabilityDoubleBookingPreventionAndReviewWorkflow() throws Exception {
        MockHttpSession touristSession = login("tourist@planxtour.local", "Tourist@123");
        MockHttpSession guideSession = login("guide@planxtour.local", "Guide@123");

        GuideProfile g1 = guideRepo.findByApprovalStatus("APPROVED").stream()
            .filter(g -> g.getUser().getEmail().equals("guide@planxtour.local")).findFirst().orElseThrow();
        Destination jaipur = destRepo.findByNameIgnoreCaseAndStateOrUtIgnoreCase("Jaipur", "Rajasthan").orElseThrow();

        // Guide blocks a date
        LocalDate blockedDate = LocalDate.now().plusDays(60);
        mockMvc.perform(post("/api/guide/availability").session(guideSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "availableDate", blockedDate.toString(), "available", false, "notes", "Unavailable"
                ))))
            .andExpect(status().isOk());

        // Booking on blocked date returns 409 Conflict
        mockMvc.perform(post("/api/tourist/bookings").session(touristSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "guideId", g1.getId(), "destinationId", jaipur.getId(),
                    "startDate", blockedDate.toString(), "endDate", blockedDate.toString(),
                    "rateType", "FULL_DAY", "groupSize", 2
                ))))
            .andExpect(status().isConflict());

        // Valid booking on open date
        LocalDate start = LocalDate.now().plusDays(70);
        LocalDate end = LocalDate.now().plusDays(71);
        MvcResult bkRes = mockMvc.perform(post("/api/tourist/bookings").session(touristSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "guideId", g1.getId(), "destinationId", jaipur.getId(),
                    "startDate", start.toString(), "endDate", end.toString(),
                    "rateType", "FULL_DAY", "groupSize", 2
                ))))
            .andExpect(status().isCreated())
            .andReturn();
        Long bookingId = objectMapper.readTree(bkRes.getResponse().getContentAsString()).get("id").asLong();

        // Guide accepts booking
        mockMvc.perform(post("/api/guide/bookings/" + bookingId + "/decision").session(guideSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("status", "ACCEPTED"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACCEPTED"));

        // Overlapping booking request returns 409 Conflict (double-booking prevention!)
        mockMvc.perform(post("/api/tourist/bookings").session(touristSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "guideId", g1.getId(), "destinationId", jaipur.getId(),
                    "startDate", start.plusDays(1).toString(), "endDate", end.plusDays(1).toString(),
                    "rateType", "FULL_DAY", "groupSize", 2
                ))))
            .andExpect(status().isConflict());

        // Review BEFORE completion is rejected
        mockMvc.perform(post("/api/tourist/reviews").session(touristSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "bookingId", bookingId, "rating", 5, "comment", "Too early review test"
                ))))
            .andExpect(status().isBadRequest());

        // Mutual completion unlocks review
        mockMvc.perform(post("/api/tourist/bookings/" + bookingId + "/confirm-complete").session(touristSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACCEPTED")); // still waiting for guide

        mockMvc.perform(post("/api/guide/bookings/" + bookingId + "/confirm-complete").session(guideSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Review now succeeds!
        mockMvc.perform(post("/api/tourist/reviews").session(touristSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "bookingId", bookingId, "rating", 5, "comment", "Wonderful tour experience!"
                ))))
            .andExpect(status().isCreated());
    }

    @Test
    void testBudgetCalculationAndItineraryGenerationWithPdf() throws Exception {
        Destination jaipur = destRepo.findByNameIgnoreCaseAndStateOrUtIgnoreCase("Jaipur", "Rajasthan").orElseThrow();

        // Budget calculation
        MvcResult bRes = mockMvc.perform(post("/api/public/budget/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "destinationId", jaipur.getId(), "days", 3, "tourists", 2
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.grandTotal").isNumber())
            .andExpect(jsonPath("$.perPersonTotal").isNumber())
            .andReturn();
        assertThat(objectMapper.readTree(bRes.getResponse().getContentAsString()).get("grandTotal").asDouble()).isGreaterThan(0);

        // Itinerary generation + PDF download
        MockHttpSession touristSession = login("tourist@planxtour.local", "Tourist@123");
        MvcResult tripRes = mockMvc.perform(post("/api/tourist/trips/generate").session(touristSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "destinationId", jaipur.getId(),
                    "title", "JUnit Jaipur Plan",
                    "startDate", LocalDate.now().plusDays(15).toString(),
                    "endDate", LocalDate.now().plusDays(17).toString(),
                    "numTourists", 2
                ))))
            .andExpect(status().isCreated())
            .andReturn();

        JsonNode tripJson = objectMapper.readTree(tripRes.getResponse().getContentAsString());
        Long tripId = tripJson.get("trip").get("id").asLong();
        assertThat(tripJson.get("items").size()).isGreaterThanOrEqualTo(3);

        MvcResult pdfRes = mockMvc.perform(get("/api/tourist/trips/" + tripId + "/pdf").session(touristSession))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andReturn();
        byte[] pdfBytes = pdfRes.getResponse().getContentAsByteArray();
        assertThat(new String(pdfBytes, 0, 5)).isEqualTo("%PDF-");
    }
}
