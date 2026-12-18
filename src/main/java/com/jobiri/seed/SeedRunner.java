package com.jobiri.seed;

import com.jobiri.activity.ActivityRepository;
import com.jobiri.candidate.CandidateRepository;
import com.jobiri.content.StaticContent;
import com.jobiri.content.StaticContentRepository;
import com.jobiri.conversation.ConversationRepository;
import com.jobiri.job.Job;
import com.jobiri.job.JobRepository;
import com.jobiri.job.JobSetupRepository;
import com.jobiri.meeting.MeetingRepository;
import com.jobiri.note.CandidateNoteRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** Puts the sample data into an empty database, and adds the short test jobs wherever they are missing. */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeedRunner implements ApplicationRunner {

    private static final String SEED_FILE = "seed/seed.json";
    private static final String QUICK_TEST_FILE = "seed/quick-test.json";
    private static final Pattern DATE = Pattern.compile("\"(\\d{4}-\\d{2}-\\d{2})(T[\\d:.]+Z)?\"");

    private final JobRepository jobRepository;
    private final JobSetupRepository setupRepository;
    private final CandidateRepository candidateRepository;
    private final ActivityRepository activityRepository;
    private final ConversationRepository conversationRepository;
    private final MeetingRepository meetingRepository;
    private final CandidateNoteRepository noteRepository;
    private final StaticContentRepository contentRepository;
    private final JsonMapper jsonMapper;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (jobRepository.count() == 0) {
            addSampleData();
        }
        for (QuickTest quickTest : jsonMapper.readValue(read(QUICK_TEST_FILE), QuickTest[].class)) {
            addQuickTest(quickTest);
        }
    }

    private void addQuickTest(QuickTest quickTest) {
        Job job = quickTest.job();
        if (jobRepository.existsById(job.getId())) {
            return;
        }
        job.setPostedOn(Instant.now());
        jobRepository.save(job);
        setupRepository.save(quickTest.setup());
        log.info("Added the test job: {}", job.getTitle());
    }

    private void addSampleData() throws IOException {
        String json = read(SEED_FILE);
        LocalDate exportedOn = LocalDate.parse(jsonMapper.readTree(json).path("exportedOn").asString());
        SeedData seed = jsonMapper.readValue(moveDates(json, ChronoUnit.DAYS.between(exportedOn, LocalDate.now())), SeedData.class);
        seed.activities().forEach(activity -> activity.setId(null));
        seed.meetings().forEach(meeting -> meeting.setId(null));
        contentRepository.saveAll(seed.content().entrySet().stream().map(item -> new StaticContent(item.getKey(), item.getValue())).toList());
        jobRepository.saveAll(seed.jobs());
        setupRepository.saveAll(seed.setups());
        candidateRepository.saveAll(seed.candidates());
        activityRepository.saveAll(seed.activities());
        conversationRepository.saveAll(seed.conversations());
        meetingRepository.saveAll(seed.meetings());
        noteRepository.saveAll(seed.notes());
        log.info("Added sample data: {} jobs and {} candidates", seed.jobs().size(), seed.candidates().size());
    }

    private String read(String file) throws IOException {
        return new ClassPathResource(file).getContentAsString(StandardCharsets.UTF_8);
    }

    /** Keeps the sample dates close to today, whenever the database is first filled. */
    private String moveDates(String json, long days) {
        return DATE.matcher(json).replaceAll(match -> "\"" + LocalDate.parse(match.group(1)).plusDays(days)
                + (match.group(2) == null ? "" : match.group(2)) + "\"");
    }
}
