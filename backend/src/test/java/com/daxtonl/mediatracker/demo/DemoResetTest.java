package com.daxtonl.mediatracker.demo;

import com.daxtonl.mediatracker.dto.MediaResponse;
import com.daxtonl.mediatracker.dto.TrackerRequest;
import com.daxtonl.mediatracker.dto.TrackerResponse;
import com.daxtonl.mediatracker.model.enums.MediaType;
import com.daxtonl.mediatracker.model.enums.Status;
import com.daxtonl.mediatracker.service.MediaService;
import com.daxtonl.mediatracker.service.TrackerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Uses its own in-memory database, because a reset deletes everything.
@SpringBootTest(properties = {
        "DB_URL=jdbc:h2:mem:demo;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "DB_USERNAME=sa",
        "DB_PASSWORD=",
        "DEMO_ALLOWED_ORIGINS=https://demo.example"
})
@ActiveProfiles("demo")
@AutoConfigureMockMvc
class DemoResetTest {
    @Autowired
    private DemoResetService resetService;
    @Autowired
    private TrackerService trackerService;
    @Autowired
    private MediaService mediaService;
    @Autowired
    private MockMvc mvc;

    @Test
    void resetRemovesVisitorChangesAndKeepsIds() throws Exception {
        resetService.reset();
        List<TrackerResponse> trackers = trackerService.findAll();
        List<MediaResponse> media = mediaService.findByTracker(1L);
        assertEquals(List.of("My Media", "Movie Night"), trackers.stream().map(TrackerResponse::name).toList());
        assertEquals(List.of(1L, 2L), trackers.stream().map(TrackerResponse::id).toList());

        trackerService.create(new TrackerRequest("Visitor's tracker"));
        mediaService.delete(media.get(0).id());
        mediaService.removeLatestLog(media.get(1).id());

        resetService.reset();
        assertEquals(trackers, trackerService.findAll());
        assertEquals(media, mediaService.findByTracker(1L));
    }

    @Test
    void examplesCoverEveryTypeAndStatus() throws Exception {
        resetService.reset();
        List<MediaResponse> media = mediaService.findByTracker(1L);
        assertEquals(Set.of(MediaType.values()),
                media.stream().map(MediaResponse::type).collect(Collectors.toSet()));
        assertEquals(Set.of(Status.values()),
                media.stream().map(MediaResponse::status).collect(Collectors.toSet()));
    }

    @Test
    void onlyTheDemoSiteMayCallTheApiFromABrowser() throws Exception {
        mvc.perform(options("/api/media/1").header("Origin", "https://demo.example")
                        .header("Access-Control-Request-Method", "PATCH"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://demo.example"));
        mvc.perform(options("/api/media/1").header("Origin", "https://other.example")
                        .header("Access-Control-Request-Method", "PATCH"))
                .andExpect(status().isForbidden());
    }
}
