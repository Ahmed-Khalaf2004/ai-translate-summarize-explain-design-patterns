package studio.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

/** Simulated model: names the building blocks it recognises in a code snippet. */
public class ExplainCodeService implements AiService {
    private static final Map<String, String> MEANINGS = new LinkedHashMap<>();

    static {
        MEANINGS.put("for", "repeats a block");
        MEANINGS.put("while", "repeats while a condition holds");
        MEANINGS.put("if", "chooses a path");
        MEANINGS.put("return", "sends a value back");
        MEANINGS.put("class", "defines a type");
        MEANINGS.put("new", "creates an object");
    }

    @Override
    public String name() { return "Explain code"; }

    @Override
    public int priceCents() { return 500; }

    @Override
    public String run(String input) {
        if (input.isBlank()) throw new IllegalArgumentException("no code to explain");
        StringJoiner parts = new StringJoiner("; ");
        MEANINGS.forEach((keyword, meaning) -> {
            if (input.matches("(?s).*\\b" + keyword + "\\b.*")) parts.add("'" + keyword + "' " + meaning);
        });
        return "Explanation: " + (parts.length() == 0 ? "a plain statement" : parts);
    }
}
