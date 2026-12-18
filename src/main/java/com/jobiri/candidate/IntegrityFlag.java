package com.jobiri.candidate;

import java.util.List;

/** Moments are empty for flags that only have a total. */
public record IntegrityFlag(String time, String label, String detail, List<FlagMoment> moments) {

    private static final String TOTAL = "Total";

    public static IntegrityFlag leftWindow(int times, String stepName, List<FlagMoment> moments) {
        return flag("Left the window", "%s during %s.".formatted(count(times), stepName), moments);
    }

    public static IntegrityFlag manyFaces(int times, List<FlagMoment> moments) {
        return flag("More than one face", "%s. Someone else was in the camera view. It can also be a picture on the wall.".formatted(count(times)), moments);
    }

    public static IntegrityFlag noFace(int times, List<FlagMoment> moments) {
        return flag("No face in view", "%s. They may have looked away, or the camera was off.".formatted(count(times)), moments);
    }

    public static IntegrityFlag secondVoice(List<FlagMoment> moments) {
        return flag("A second voice", "%s. It can also be background talk. Listen to the recording to be sure.".formatted(count(moments.size())), moments);
    }

    private static IntegrityFlag flag(String label, String detail, List<FlagMoment> moments) {
        String time = moments.isEmpty() ? TOTAL : "%02d:%02d".formatted(moments.get(0).at() / 60, moments.get(0).at() % 60);
        return new IntegrityFlag(time, label, detail, moments);
    }

    private static String count(int times) {
        return times + (times == 1 ? " time" : " times");
    }
}
