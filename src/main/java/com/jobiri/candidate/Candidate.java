package com.jobiri.candidate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
@Entity
@Table(name = "candidate", uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "email"}))
public class Candidate {

    @Id
    @Column(length = 120)
    private String id;
    @Column(name = "job_id", length = 120, nullable = false)
    private String jobId;
    private String name;
    @Column(length = 190, nullable = false)
    private String email;
    private String phone;
    private String city;
    @Column(name = "present_role")
    private String currentRole;
    private double experienceYears;
    private String noticePeriod;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> skills;
    private String education;
    private String source;
    private Double currentCtc;
    private Double expectedCtc;
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode workHistory;
    private Instant appliedOn;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<FormAnswer> formAnswers;
    private Double testScore;
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode testAnswers;
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode coding;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<IntegrityFlag> testFlags;
    private Double resumeMatch;
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode resumeReport;
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private CandidateStage stage;
    private boolean movedByAdmin;
    @JdbcTypeCode(SqlTypes.JSON)
    private StepInvite nextInvite;
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode interview;

    public void setCoding(JsonNode coding) {
        this.coding = nullIfEmpty(coding);
    }

    public void setResumeReport(JsonNode resumeReport) {
        this.resumeReport = nullIfEmpty(resumeReport);
    }

    public void setInterview(JsonNode interview) {
        this.interview = nullIfEmpty(interview);
    }

    /** Jackson reads a JSON null as a NullNode, which would look like a saved result. */
    private JsonNode nullIfEmpty(JsonNode value) {
        return value == null || value.isNull() ? null : value;
    }
}
