package com.jobiri.interview;

import com.fasterxml.jackson.annotation.JsonValue;
import com.jobiri.job.IntegrityCheck;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Things the candidate's browser notices during the interview. The "on" events say that a check really started, so no flags does mean a clean interview. */
@Getter
@RequiredArgsConstructor
public enum SessionEvent {
    LEFT_WINDOW("left-window", IntegrityCheck.TAB_SWITCH, "Left the window", "They opened another tab, window or app during the interview."),
    MANY_FACES("many-faces", IntegrityCheck.FACES, "More than one face", "Someone else was in the camera view. It can also be a picture on the wall."),
    NO_FACE("no-face", IntegrityCheck.FACES, "No face in view", "They may have turned away or left the camera view."),
    CAMERA_OFF("camera-off", IntegrityCheck.FACES, "Camera off", "The camera gave no picture, so nothing could be checked at that time."),
    VIRTUAL_CAMERA("virtual-camera", IntegrityCheck.FACES, "Virtual camera", "The video came from a program, not a real camera. It can show a prepared video."),
    PHONE_VISIBLE("phone-visible", IntegrityCheck.PHONE_VISIBLE, "Phone in view", "Something that looks like a phone was in front of the camera."),
    LOOKING_AWAY("looking-away", IntegrityCheck.LOOKING_AWAY, "Looked away", "They looked to the side or down for 4 seconds or more. People also do this when they think."),
    MANY_GLANCES("many-glances", IntegrityCheck.LOOKING_AWAY, "Many quick looks away", "Their eyes went to the side or down 6 times in a minute. They may be reading from something."),
    SECOND_SCREEN("second-screen", IntegrityCheck.SECOND_SCREEN, "Second screen", "Another screen was connected to their computer."),
    COPIED_TEXT("copied-text", IntegrityCheck.COPY_PASTE, "Copied text", "They copied text from the interview page."),
    SCREEN_SHARE_STOPPED("screen-share-stopped", null, "Screen sharing stopped", "They stopped sharing their screen, so it was not recorded after this."),
    FACE_CHECK_ON("face-check-on", null, null, null),
    ATTENTION_CHECK_ON("attention-check-on", null, null, null),
    SCREEN_CHECK_ON("screen-check-on", null, null, null);

    @JsonValue
    private final String value;
    /** The check HR must turn on for this flag. Null when no check is needed. */
    private final IntegrityCheck check;
    /** Null for events that are not flags. */
    private final String label;
    private final String meaning;
}
