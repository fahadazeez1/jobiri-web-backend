package com.jobiri.interview;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** One try at the AI interview. Its id is also the LiveKit room name. */
@Getter
@Setter
@Entity
// Parts of the recording are saved at the same time as the status, so each update writes only its own columns.
@DynamicUpdate
@Table(name = "interview_session", indexes = @Index(columnList = "candidate_id"))
public class InterviewSession {

    @Id
    @Column(length = 36)
    private String id;
    @Column(name = "candidate_id", length = 120, nullable = false)
    private String candidateId;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private InterviewStatus status;
    /** False for a video interview in the browser. */
    private boolean phoneCall;
    /** Set when nobody answered and HR allows another call. */
    private Instant retryAt;
    /** Null when nobody picked up. */
    private Integer talkSeconds;
    private int leftWindowCount;
    private int noFaceCount;
    private int manyFacesCount;
    private int faceCheckCount;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<SessionMoment> moments;
    @Embedded
    @AttributeOverride(name = "parts", column = @Column(name = "recording_parts"))
    @AttributeOverride(name = "bytes", column = @Column(name = "recording_bytes"))
    @AttributeOverride(name = "type", column = @Column(name = "recording_type", length = 20))
    private RecordingFile camera = new RecordingFile();
    @Embedded
    @AttributeOverride(name = "parts", column = @Column(name = "screen_parts", columnDefinition = "int not null default 0"))
    @AttributeOverride(name = "bytes", column = @Column(name = "screen_bytes", columnDefinition = "bigint not null default 0"))
    @AttributeOverride(name = "type", column = @Column(name = "screen_type", length = 20))
    private RecordingFile screen = new RecordingFile();
    @JdbcTypeCode(SqlTypes.JSON)
    private List<TranscriptLine> transcript;
    private String problem;
    private Instant createdAt;
    private Instant endedAt;

    public RecordingFile recording(RecordingKind kind) {
        return kind == RecordingKind.SCREEN ? screen : camera;
    }
}
