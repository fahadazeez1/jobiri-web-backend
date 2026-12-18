package com.jobiri.interview;

import jakarta.persistence.Column;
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
    private int leftWindowCount;
    private int noFaceCount;
    private int manyFacesCount;
    private int faceCheckCount;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<SessionMoment> moments;
    private int recordingParts;
    private long recordingBytes;
    @Column(length = 20)
    private String recordingType;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<TranscriptLine> transcript;
    private String problem;
    private Instant createdAt;
    private Instant endedAt;
}
