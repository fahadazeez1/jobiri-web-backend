package com.jobiri.job;

import com.jobiri.candidate.ApplicantCount;
import com.jobiri.candidate.CandidateRepository;
import com.jobiri.common.ConstantExtension;
import com.jobiri.common.HelperService;
import com.jobiri.content.ContentService;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final JobSetupRepository setupRepository;
    private final CandidateRepository candidateRepository;
    private final ContentService contentService;
    private final ApplicationEventPublisher events;
    private final HelperService helper;

    public List<Job> findAll() {
        return jobRepository.findAll(Sort.by(Sort.Order.desc("postedOn").nullsFirst()));
    }

    public Job find(String jobId) {
        return jobRepository.findById(jobId).orElseThrow(() -> helper.notFound("This job does not exist"));
    }

    public Job findLive(String jobId) {
        Job job = find(jobId);
        if (job.getStatus() != JobStatus.LIVE) {
            throw helper.conflict("This job is not taking applications");
        }
        return job;
    }

    public List<JobSetup> findSetups() {
        return setupRepository.findAll();
    }

    public List<JobSetup> findSetupsByTitle(String title) {
        return setupRepository.findByJobIdIn(jobRepository.findByTitleIgnoreCase(title).stream().map(Job::getId).toList());
    }

    public SetupType setupType(String type) {
        return Arrays.stream(SetupType.values()).filter(item -> item.value().equals(type)).findFirst()
                .orElseThrow(() -> helper.notFound("There is no setup of this type"));
    }

    public JsonNode interviewSetup(String jobId) {
        return setupRepository.findByJobIdAndType(jobId, SetupType.INTERVIEW).map(JobSetup::getContent)
                .orElseThrow(() -> helper.notFound("This job has no interview questions"));
    }

    /** True when HR chose this way, "video" or "phone", for the AI interview. */
    public boolean interviewsBy(String jobId, String mode) {
        return StreamSupport.stream(interviewSetup(jobId).path("modes").spliterator(), false).anyMatch(item -> mode.equals(item.asString()));
    }

    /** On unless HR turned it off. */
    public boolean recordsVideo(String jobId) {
        return interviewSetup(jobId).path("recordVideo").asBoolean(true);
    }

    /** Off unless HR turned it on, because a screen can show private things. */
    public boolean recordsScreen(String jobId) {
        return interviewSetup(jobId).path("recordScreen").asBoolean(false);
    }

    /** Live jobs, plus the one being opened, so people who already applied can still see a closed job. */
    public PublicJobs findPublic(String jobId) {
        List<Job> live = jobRepository.findByStatusOrderByPostedOnDesc(JobStatus.LIVE);
        boolean missing = jobId != null && live.stream().noneMatch(job -> job.getId().equals(jobId));
        Optional<Job> closed = missing ? jobRepository.findById(jobId).filter(job -> job.getStatus() == JobStatus.CLOSED) : Optional.empty();
        List<Job> jobs = Stream.concat(closed.stream(), live.stream()).toList();
        List<JobSetup> setups = setupRepository.findByJobIdIn(jobs.stream().map(Job::getId).toList());
        setups.stream().filter(setup -> setup.getType() == SetupType.INTERVIEW).forEach(setup -> setup.setContent(hideAnswers(setup.getContent())));
        Map<String, Long> applicants = candidateRepository.countApplicants().stream()
                .collect(Collectors.toMap(ApplicantCount::getJobId, ApplicantCount::getTotal));
        return new PublicJobs(jobs, setups, applicants);
    }

    @Transactional
    public Job create(CreateJobRequest request) {
        Job job = new Job();
        job.setId(freeId(request.title()));
        job.setTitle(request.title().trim());
        job.setDepartment(request.department());
        job.setLocation(request.location());
        job.setWorkMode(request.workMode());
        job.setEmploymentType(request.employmentType());
        job.setExperience(request.experience());
        job.setLevel(request.level());
        job.setSalary(request.salary());
        job.setStatus(JobStatus.DRAFT);
        job.setClosesOn(request.closesOn());
        job.setOpenings(request.openings());
        job.setHiringManager(Objects.requireNonNullElse(request.hiringManager(), ConstantExtension.ADMIN_NAME));
        job.setDescription(request.description());
        job.setResponsibilities(orEmpty(request.responsibilities()));
        job.setRequirements(orEmpty(request.requirements()));
        job.setPerks(orEmpty(request.perks()));
        job.setSkills(request.skills());
        job.setSteps(request.steps());
        job.setShortlistSize(request.shortlistSize());
        saveSetup(job.getId(), SetupType.INTERVIEW, contentService.find(ConstantExtension.CONTENT_DEFAULT_INTERVIEW));
        return jobRepository.save(job);
    }

    @Transactional
    public Job saveFlow(String jobId, SaveFlowRequest request) {
        Job job = find(jobId);
        job.setSteps(request.steps());
        job.setShortlistSize(request.shortlistSize());
        job.setSuggestAfter(request.suggestAfter());
        if (request.suggestAfter() != null && request.suggestAfter() < request.shortlistSize()) {
            throw helper.badRequest("To suggest %d people, wait for at least %d interviews".formatted(request.shortlistSize(), request.shortlistSize()));
        }
        if (request.publish()) {
            if (request.steps().isEmpty()) {
                throw helper.badRequest("Add at least one step first");
            }
            boolean hasInterview = request.steps().stream().anyMatch(step -> step.type() == FlowStepType.AI_INTERVIEW);
            if (hasInterview && request.suggestAfter() == null) {
                throw helper.badRequest("Say after how many interviews you want the suggestion");
            }
            job.setStatus(JobStatus.LIVE);
            job.setPostedOn(Instant.now());
        }
        events.publishEvent(new ShortlistCheck(jobId));
        return jobRepository.save(job);
    }

    @Transactional
    public Job setStatus(String jobId, JobStatus status) {
        Job job = find(jobId);
        job.setStatus(status);
        events.publishEvent(new ShortlistCheck(jobId));
        return jobRepository.save(job);
    }

    @Transactional
    public JobSetup saveSetup(String jobId, SetupType type, JsonNode content) {
        if (!(content instanceof ObjectNode object)) {
            throw helper.badRequest("The questions are missing");
        }
        JobSetup setup = setupRepository.findByJobIdAndType(jobId, type).orElseGet(JobSetup::new);
        setup.setJobId(jobId);
        setup.setType(type);
        setup.setContent(object.deepCopy().put("jobId", jobId));
        return setupRepository.save(setup);
    }

    /** Candidates need the number of questions and the length, never the expected answers or HR's instructions. */
    private JsonNode hideAnswers(JsonNode setup) {
        ObjectNode copy = (ObjectNode) setup.deepCopy();
        copy.put("neverAsk", "");
        copy.put("instructions", "");
        copy.path("scripts").forEach(script -> script.path("questions").forEach(question -> {
            if (question instanceof ObjectNode item) {
                item.put("text", "");
                item.put("expected", "");
                item.put("followUpText", "");
            }
        }));
        return copy;
    }

    private String freeId(String title) {
        String slug = helper.toSlug(title);
        String base = slug.isEmpty() ? "job" : slug;
        if (!jobRepository.existsById(base)) {
            return base;
        }
        return base + "-" + Long.toString(System.currentTimeMillis(), Character.MAX_RADIX);
    }

    private List<String> orEmpty(List<String> values) {
        return Objects.requireNonNullElse(values, List.of());
    }
}
