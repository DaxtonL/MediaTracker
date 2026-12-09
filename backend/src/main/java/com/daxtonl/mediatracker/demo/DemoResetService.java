package com.daxtonl.mediatracker.demo;

import com.daxtonl.mediatracker.importer.JsonTrackerImporter;
import com.daxtonl.mediatracker.repository.TrackerRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

// Replaces everything in the database with the example trackers. Only exists in the demo profile.
@Service
@Profile("demo")
public class DemoResetService {
    private static final List<String> EXAMPLES = List.of("demo/1-my-media.json", "demo/2-movie-night.json");

    private final JdbcTemplate jdbc;
    private final TrackerRepository trackerRepository;
    private final JsonTrackerImporter importer;

    public DemoResetService(JdbcTemplate jdbc, TrackerRepository trackerRepository, JsonTrackerImporter importer) {
        this.jdbc = jdbc;
        this.trackerRepository = trackerRepository;
        this.importer = importer;
    }

    // One transaction: if loading the examples fails, the old data is kept.
    @Transactional(rollbackFor = IOException.class)
    public void reset() throws IOException {
        // Restart the IDs so links like /trackers/1 keep working.
        // On Postgres this also locks the tables, so visitors can't write halfway through a reset.
        for (String table : List.of("tracker", "media", "view_log")) {
            jdbc.execute("alter table " + table + " alter column id restart with 1");
        }
        trackerRepository.deleteAllInBatch();   // foreign keys cascade to media and logs

        for (String example : EXAMPLES) {
            try (InputStream in = new ClassPathResource(example).getInputStream()) {
                importer.importStream(in, example);
            }
        }
    }
}
