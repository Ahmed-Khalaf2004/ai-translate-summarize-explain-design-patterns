package studio.service;

/** Simulated model: keeps the opening sentence, which usually carries the main idea. */
public class SummarizeService implements AiService {
    @Override
    public String name() { return "Summarize text"; }

    @Override
    public int priceCents() { return 300; }

    @Override
    public String run(String input) {
        if (input.isBlank()) throw new IllegalArgumentException("nothing to summarize");
        String firstSentence = input.trim().split("(?<=[.!?])\\s+")[0];
        return "Summary: " + firstSentence;
    }
}
