package com.pune.crowdprediction.controller;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.LiveCrowdReport;
import com.pune.crowdprediction.model.ParkingStatus;
import com.pune.crowdprediction.model.TimeSlot;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.repository.CrowdReportPhotoRepository;
import com.pune.crowdprediction.repository.LiveCrowdReportRepository;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.repository.TouristPlaceRepository;
import com.pune.crowdprediction.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
    private CrowdReportPhotoRepository crowdReportPhotoRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.upload.dir:uploads/crowd-reports}")
    private String uploadDir;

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

        var latestReport = liveCrowdReportRepository.findAllWithUserAndPlaceOrderByReportedAtDesc().get(0);
        assertEquals("/reports/" + latestReport.getReportId() + "/photo", latestReport.getPhotoUrl());
        assertTrue(crowdReportPhotoRepository.findById(latestReport.getReportId()).isPresent());

        mockMvc.perform(get(latestReport.getPhotoUrl()).session(session))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(pngHeader));

        // Verify Verified On-Site badge & comment render on dashboard
        mockMvc.perform(get("/predictions/" + sinhagad.getPlaceId())
                        .param("date", tomorrow.toString())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Verified On-Site")))
                .andExpect(content().string(containsString("Queue at Kalyan Darwaza")))
                .andExpect(content().string(containsString(latestReport.getPhotoUrl())));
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

    @Test
    @WithMockUser(username = "admin@pune.travel", roles = "ADMIN")
    void missingLegacyUploadUrlIsSkippedWhileExistingLegacyUploadIsServed() throws Exception {
        TouristPlace shaniwar = placeRepository.findByNameIgnoreCase("Shaniwar Wada").orElseThrow();
        var tourist = userRepository.findByEmailIgnoreCase("tourist@pune.travel").orElseThrow();

        String missingUrl = "/uploads/crowd-reports/missing-legacy-photo.jpg";
        LiveCrowdReport missingReport = new LiveCrowdReport();
        missingReport.setUser(tourist);
        missingReport.setPlace(shaniwar);
        missingReport.setCrowdLevel(CrowdLevel.LOW);
        missingReport.setParkingStatus(ParkingStatus.AVAILABLE);
        missingReport.setComment("Legacy missing file report");
        missingReport.setPhotoUrl(missingUrl);
        missingReport.setReportedAt(LocalDateTime.now());
        liveCrowdReportRepository.save(missingReport);

        Path uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadRoot);
        Path existingFile = uploadRoot.resolve("existing-legacy-photo.jpg");
        byte[] jpgHeader = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
        Files.write(existingFile, jpgHeader);
        String existingUrl = "/uploads/crowd-reports/existing-legacy-photo.jpg";

        LiveCrowdReport existingReport = new LiveCrowdReport();
        existingReport.setUser(tourist);
        existingReport.setPlace(shaniwar);
        existingReport.setCrowdLevel(CrowdLevel.MODERATE);
        existingReport.setParkingStatus(ParkingStatus.FILLING_FAST);
        existingReport.setComment("Legacy existing file report");
        existingReport.setPhotoUrl(existingUrl);
        existingReport.setReportedAt(LocalDateTime.now());
        liveCrowdReportRepository.save(existingReport);

        try {
            mockMvc.perform(get("/predictions/" + shaniwar.getPlaceId()))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Legacy missing file report")))
                    .andExpect(content().string(not(containsString(missingUrl))))
                    .andExpect(content().string(containsString(existingUrl)));

            mockMvc.perform(get("/admin").param("tab", "moderation"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Unavailable (missing file)")))
                    .andExpect(content().string(not(containsString(missingUrl))))
                    .andExpect(content().string(containsString(existingUrl)));

            mockMvc.perform(get(existingUrl))
                    .andExpect(status().isOk())
                    .andExpect(content().bytes(jpgHeader));
        } finally {
            liveCrowdReportRepository.deleteById(missingReport.getReportId());
            liveCrowdReportRepository.deleteById(existingReport.getReportId());
            Files.deleteIfExists(existingFile);
        }
    }
}
