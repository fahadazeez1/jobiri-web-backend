package com.jobiri.interview;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

/** How much of one recording is saved so far. */
@Getter
@Setter
@Embeddable
public class RecordingFile {

    private int parts;
    private long bytes;
    @Column(length = 20)
    private String type;
}
