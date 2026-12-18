package com.jobiri.job;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The cheating checks HR can turn on for a job. The values are also used in jobiri-web. */
@Getter
@RequiredArgsConstructor
public enum IntegrityCheck {
    TAB_SWITCH("tab-switch", "Leaving the tab or window"),
    FACES("multiple-faces", "More than one face, no face, or camera off"),
    LOOKING_AWAY("looking-away", "Looking away from the screen"),
    PHONE_VISIBLE("phone-visible", "A phone in front of the camera"),
    SECOND_SCREEN("second-screen", "A second screen connected"),
    SECOND_VOICE("second-voice", "A second voice in the room"),
    COPY_PASTE("copy-paste", "Copy and paste");

    private final String value;
    private final String label;
}
