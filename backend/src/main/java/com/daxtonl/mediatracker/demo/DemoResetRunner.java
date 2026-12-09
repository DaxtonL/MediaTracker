package com.daxtonl.mediatracker.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Free hosting puts the app to sleep when idle, so a nightly timer alone would rarely fire.
// Resetting at startup as well means every wake-up starts from fresh example data.
@Component
@Profile("demo")
@EnableScheduling
public class DemoResetRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoResetRunner.class);

    private final DemoResetService resetService;

    public DemoResetRunner(DemoResetService resetService) {
        this.resetService = resetService;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        resetService.reset();
        log.info("Demo data reset at startup");
    }

    @Scheduled(cron = "${mediatracker.demo.reset-cron}", zone = "${mediatracker.demo.reset-zone}")
    public void nightlyReset() throws IOException {
        resetService.reset();
        log.info("Demo data reset on schedule");
    }
}
