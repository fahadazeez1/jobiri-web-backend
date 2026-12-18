package com.jobiri.job;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "job")
public class Job {

    @Id
    @Column(length = 120)
    private String id;
    private String title;
    private String department;
    private String location;
    private String workMode;
    private String employmentType;
    private String experience;
    /** Empty for jobs posted before the level was asked. */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private JobLevel level;
    private String salary;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private JobStatus status;
    private Instant postedOn;
    private LocalDate closesOn;
    private int openings;
    private String hiringManager;
    @Column(columnDefinition = "text")
    private String description;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> responsibilities;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> requirements;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> perks;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> skills;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<FlowStep> steps;
    private int shortlistSize;
    /** Suggest the best people after this many have finished the AI interview. Null until HR answers. */
    private Integer suggestAfter;
    private Instant suggestedAt;
}
