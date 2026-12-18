package com.jobiri.interview;

import com.jobiri.candidate.CandidateService;
import com.jobiri.common.HelperService;
import com.jobiri.job.JobService;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps one video file per interview. The browser sends it in small parts while the interview runs. */
@Service
@RequiredArgsConstructor
public class RecordingService {

    public static final int MAX_PART_BYTES = 8 * 1024 * 1024;
    private static final long MAX_FILE_BYTES = 1024L * 1024 * 1024;
    /** The last parts may still be on their way when the interview ends. */
    private static final Duration LATE_PARTS = Duration.ofMinutes(5);
    private static final Set<String> TYPES = Set.of("video/webm", "video/mp4");
    private static final Set<InterviewStatus> NO_RESULT = EnumSet.of(InterviewStatus.INTERRUPTED, InterviewStatus.FAILED);

    private final InterviewSessionRepository sessionRepository;
    private final CandidateService candidateService;
    private final JobService jobService;
    private final RecordingProperties properties;
    private final HelperService helper;

    /** Parts must arrive in order. A part that was already saved is ignored, so the browser can safely try again. */
    @Transactional
    public void addPart(String interviewId, int part, MediaType type, byte[] bytes) {
        InterviewSession session = find(interviewId);
        boolean tooLate = session.getEndedAt() != null && session.getEndedAt().plus(LATE_PARTS).isBefore(Instant.now());
        String jobId = candidateService.find(session.getCandidateId()).getJobId();
        if (tooLate || NO_RESULT.contains(session.getStatus()) || !jobService.recordsVideo(jobId)) {
            throw helper.conflict("This interview is not being recorded");
        }
        String fileType = type.getType() + "/" + type.getSubtype();
        if (!TYPES.contains(fileType) || bytes.length == 0 || bytes.length > MAX_PART_BYTES
                || session.getRecordingBytes() + bytes.length > MAX_FILE_BYTES) {
            throw helper.badRequest("This part of the recording cannot be saved");
        }
        if (part < session.getRecordingParts()) {
            return;
        }
        if (part > session.getRecordingParts()) {
            throw helper.conflict("A part of the recording is missing");
        }
        write(session, bytes);
        session.setRecordingType(fileType);
        session.setRecordingParts(part + 1);
        session.setRecordingBytes(session.getRecordingBytes() + bytes.length);
    }

    public InterviewSession findRecorded(String interviewId) {
        InterviewSession session = find(interviewId);
        if (session.getRecordingBytes() == 0 || !Files.exists(file(session))) {
            throw helper.notFound("This interview has no recording");
        }
        return session;
    }

    public Resource open(InterviewSession session) {
        return new FileSystemResource(file(session));
    }

    /** An interview without a result is taken again, so nobody needs its video. */
    public void delete(InterviewSession session) {
        try {
            Files.deleteIfExists(file(session));
            session.setRecordingBytes(0);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /** Writes after the last saved part, so half a part from a failed try is overwritten. */
    private void write(InterviewSession session, byte[] bytes) {
        try {
            Files.createDirectories(properties.folder());
            try (FileChannel channel = FileChannel.open(file(session), StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                channel.truncate(session.getRecordingBytes());
                channel.position(session.getRecordingBytes());
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
            }
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private Path file(InterviewSession session) {
        return properties.folder().resolve(session.getId());
    }

    private InterviewSession find(String interviewId) {
        return sessionRepository.findById(interviewId).orElseThrow(() -> helper.notFound("This interview does not exist"));
    }
}
