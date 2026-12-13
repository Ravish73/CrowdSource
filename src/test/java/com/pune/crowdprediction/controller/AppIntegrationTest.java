package com.pune.crowdprediction.controller;

import com.pune.crowdprediction.model.TimeSlot;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.repository.LiveCrowdReportRepository;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.repository.TouristPlaceRepository;
import com.pune.crowdprediction.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AppIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TouristPlaceRepository placeRepository;

    @Autowired
    private PlannedVisitRepository plannedVisitRepository;

    @Autowired
    private LiveCrowdReportRepository liveCrowdReportRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void seededTwelvePuneDestinationsExist() {
        assertEquals(12, placeRepository.count());
        assertTrue(placeRepository.findByNameIgnoreCase("Sinhagad Fort").isPresent());
        assertTrue(placeRepository.findByNameIgnoreCase("Shaniwar Wada").isPresent());
    }

    @Test
    void registerCreatesTouristAccount() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Meera Patil")
                        .param("email", "meera.test@pune.travel")
                        .param("password", "Secret@123")
                        .param("confirmPassword", "Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        assertTrue(userRepository.existsByEmailIgnoreCase("meera.test@pune.travel"));
    }

    @Test
    @WithMockUser(username = "tourist@pune.travel", roles = "TOURIST")
    void mandatoryPlanGateBlocksPredictionUntilSubmittedThenUnlocksAndAcceptsLiveReport() throws Exception {
        TouristPlace sinhagad = placeRepository.findByNameIgnoreCase("Sinhagad Fort").orElseThrow();
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        MockHttpSession session = new MockHttpSession();

        // 1. Direct access to /predictions/{id} before submitting /plan-visit is blocked by gate
        mockMvc.perform(get("/predictions/" + sinhagad.getPlaceId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/plan-visit?gateRequired=true"));

        // 2. Submit /plan-visit unlocks gate and redirects to prediction dashboard
        mockMvc.perform(post("/plan-visit")
                        .session(session)
                        .with(csrf())
                        .param("placeId", sinhagad.getPlaceId().toString())
                        .param("visitDate", tomorrow.toString())
                        .param("timeSlot", TimeSlot.MORNING.name())
                        .param("groupSize", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/predictions/" + sinhagad.getPlaceId() + "?date=" + tomorrow));

        // Re-submitting same user + place + date updates existing row rather than duplicating
        mockMvc.perform(post("/plan-visit")
                        .session(session)
                        .with(csrf())
                        .param("placeId", sinhagad.getPlaceId().toString())
                        .param("visitDate", tomorrow.toString())
                        .param("timeSlot", TimeSlot.EVENING.name())
                        .param("groupSize", "6"))
                .andExpect(status().is3xxRedirection());

        var tourist = userRepository.findByEmailIgnoreCase("tourist@pune.travel").orElseThrow();
        var updatedPlan = plannedVisitRepository
                .findByUser_UserIdAndPlace_PlaceIdAndVisitDate(tourist.getUserId(), sinhagad.getPlaceId(), tomorrow)
                .orElseThrow();
        assertEquals(6, updatedPlan.getGroupSize());
        assertEquals(TimeSlot.EVENING, updatedPlan.getTimeSlot());

        // 3. Dashboard renders prediction, destination info, alternatives, and live feed
        mockMvc.perform(get("/predictions/" + sinhagad.getPlaceId())
                        .param("date", tomorrow.toString())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sinhagad Fort")))
                .andExpect(content().string(containsString("Less Crowded Alternatives Nearby")))
                .andExpect(content().string(containsString("Live Crowd Status")));

        // 4. Submit Live Crowd Report with optional PNG image and on-site GPS coordinates (<2km)
        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile photo = new MockMultipartFile("photo", "gate.png", "image/png", pngHeader);

        long beforeReports = liveCrowdReportRepository.count();
        MvcResult reportResult = mockMvc.perform(multipart("/places/" + sinhagad.getPlaceId() + "/reports")
                        .file(photo)
                        .session(session)
                        .with(csrf())
                        .param("redirectDate", tomorrow.toString())
                        .param("crowdLevel", "HIGH")
                        .param("parkingStatus", "FILLING_FAST")
                        .param("waitTimeMinutes", "20")
                        .param("comment", "Queue at Kalyan Darwaza")
                        .param("userLat", "18.3665")
                        .param("userLng", "73.7562"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        assertTrue(reportResult.getResponse().getRedirectedUrl().contains("/predictions/" + sinhagad.getPlaceId()));
        assertEquals(beforeReports + 1, liveCrowdReportRepository.count());

        // Verify Verified On-Site badge & comment render on dashboard
        mockMvc.perform(get("/predictions/" + sinhagad.getPlaceId())
                        .param("date", tomorrow.toString())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Verified On-Site")))
                .andExpect(content().string(containsString("Queue at Kalyan Darwaza")));
    }

    @Test
    @WithMockUser(username = "tourist@pune.travel", roles = "TOURIST")
    void touristCannotAccessAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@pune.travel", roles = "ADMIN")
    void adminCanAccessDashboardAndManageHolidays() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Heritage Crowd Admin Console")));

        mockMvc.perform(post("/admin/holidays")
                        .with(csrf())
                        .param("eventName", "Gudi Padwa")
                        .param("eventDate", LocalDate.now().plusDays(15).toString())
                        .param("surgeFactor", "0.90"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?tab=holidays"));
    }
}
