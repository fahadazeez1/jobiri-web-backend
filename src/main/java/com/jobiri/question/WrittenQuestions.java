package com.jobiri.question;

import java.util.List;

/** What the AI sends back, before it is checked. */
public record WrittenQuestions(List<Interview> interview, List<Assessment> assessment, List<Form> form, List<Coding> coding) {

    public record Interview(String text, String expected, String skillId) {
    }

    /** answer is the text of the correct option. */
    public record Assessment(String text, List<String> options, String answer) {
    }

    public record Form(String label, String type, List<String> options) {
    }

    public record Coding(String title, String prompt, String functionName, String starterCode, String solution, List<Example> tests) {
    }

    public record Example(String input, String expected) {
    }
}
