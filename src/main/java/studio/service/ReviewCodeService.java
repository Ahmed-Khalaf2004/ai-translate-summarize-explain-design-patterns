package studio.service;

import java.util.ArrayList;
import java.util.List;

/** Simulated model: checks a few habits a human reviewer would flag first. */
public class ReviewCodeService implements AiService {
    @Override
    public String name() { return "Review code"; }

    @Override
    public int priceCents() { return 800; }

    @Override
    public String run(String input) {
        if (input.isBlank()) throw new IllegalArgumentException("no code to review");
        List<String> remarks = new ArrayList<>();
        if (input.contains("TODO")) remarks.add("unfinished TODO");
        if (input.contains("System.out")) remarks.add("prints directly to the console");
        if (input.contains("== null")) remarks.add("null check: could the value be required instead?");
        return "Review: " + (remarks.isEmpty() ? "no remarks" : String.join("; ", remarks));
    }
}
