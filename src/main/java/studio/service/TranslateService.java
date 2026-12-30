package studio.service;

import java.util.Map;
import java.util.StringJoiner;

/** Simulated model: a tiny English to French dictionary keeps the demo offline and predictable. */
public class TranslateService implements AiService {
    private static final Map<String, String> DICTIONARY = Map.of(
            "hello", "bonjour", "world", "monde", "good", "bon", "morning", "matin",
            "student", "etudiant", "book", "livre", "thanks", "merci", "friend", "ami");

    @Override
    public String name() { return "Translate to French"; }

    @Override
    public int priceCents() { return 400; }

    @Override
    public String run(String input) {
        if (input.isBlank()) throw new IllegalArgumentException("nothing to translate");
        StringJoiner translated = new StringJoiner(" ");
        for (String word : input.trim().toLowerCase().split("\\W+")) {
            // Unknown words stay visible in brackets instead of silently disappearing.
            translated.add(DICTIONARY.getOrDefault(word, "[" + word + "]"));
        }
        return "Translation: " + translated;
    }
}
