package studio.service;

/** One task the studio sells. The rest of the app knows only this type, never a concrete service. */
public interface AiService {
    String name();

    int priceCents();

    /** Throws IllegalArgumentException when the input cannot be processed. */
    String run(String input);
}
