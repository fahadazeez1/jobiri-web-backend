package com.jobiri.seed;

import com.jobiri.activity.ActivityRepository;
import com.jobiri.candidate.CandidateRepository;
import com.jobiri.common.ConstantExtension;
import com.jobiri.content.StaticContent;
import com.jobiri.content.StaticContentRepository;
import com.jobiri.conversation.ConversationRepository;
import com.jobiri.job.IntegrityCheck;
import com.jobiri.job.Job;
import com.jobiri.job.JobRepository;
import com.jobiri.job.JobSetup;
import com.jobiri.job.JobSetupRepository;
import com.jobiri.job.SetupType;
import com.jobiri.meeting.MeetingRepository;
import com.jobiri.note.CandidateNoteRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Puts the sample data into an empty database, and adds the short test jobs wherever they are missing. */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeedRunner implements ApplicationRunner {

    private static final String SEED_FILE = "seed/seed.json";
    private static final String QUICK_TEST_FILE = "seed/quick-test.json";
    private static final String CHECKS = "integrityChecks";
    private static final List<IntegrityCheck> NEW_CHECKS = List.of(IntegrityCheck.LOOKING_AWAY, IntegrityCheck.PHONE_VISIBLE, IntegrityCheck.SECOND_SCREEN);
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
        turnOnNewChecks();
    }

    /** Runs once. Jobs that already watch the camera also get the newer camera and screen checks. HR can turn them off again. */
    private void turnOnNewChecks() {
        StaticContent defaults = contentRepository.findById(ConstantExtension.CONTENT_DEFAULT_INTERVIEW).orElse(null);
        if (defaults == null || hasCheck(defaults.getContent(), IntegrityCheck.LOOKING_AWAY)) {
            return;
        }
        defaults.setContent(withNewChecks(defaults.getContent()));
        contentRepository.save(defaults);
        List<JobSetup> setups = setupRepository.findByType(SetupType.INTERVIEW).stream()
                .filter(setup -> hasCheck(setup.getContent(), IntegrityCheck.FACES)).toList();
        setups.forEach(setup -> setup.setContent(withNewChecks(setup.getContent())));
        setupRepository.saveAll(setups);
        log.info("Turned on the new cheating checks for {} jobs", setups.size());
    }

    private boolean hasCheck(JsonNode setup, IntegrityCheck check) {
        return StreamSupport.stream(setup.path(CHECKS).spliterator(), false).anyMatch(item -> check.getValue().equals(item.asString()));
    }

    private JsonNode withNewChecks(JsonNode setup) {
        ObjectNode changed = setup.deepCopy().asObject();
        ArrayNode checks = changed.withArray(CHECKS);
        NEW_CHECKS.stream().filter(check -> !hasCheck(setup, check)).forEach(check -> checks.add(check.getValue()));
        return changed;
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
