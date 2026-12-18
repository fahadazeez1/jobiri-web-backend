package com.jobiri.job;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

/** The questions and rules of one step. The shape of content depends on the type. */
@Getter
@Setter
@Entity
@Table(name = "job_setup", uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "setup_type"}))
public class JobSetup {

    @Id
    @JsonIgnore
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "job_id", length = 120, nullable = false)
    private String jobId;
    @Enumerated(EnumType.STRING)
    @Column(name = "setup_type", length = 20, nullable = false)
    private SetupType type;
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode content;
}
