package com.jobiri.conversation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "conversation")
public class Conversation {

    @Id
    @Column(length = 120)
    private String candidateId;
    private boolean unread;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<ChatMessage> messages;
}
