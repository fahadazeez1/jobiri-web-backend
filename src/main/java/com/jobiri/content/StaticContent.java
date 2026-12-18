package com.jobiri.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

/** Dropdown lists, plans, message templates and question suggestions. */
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "static_content")
public class StaticContent {

    @Id
    @Column(name = "content_name", length = 60)
    private String name;
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode content;
}
