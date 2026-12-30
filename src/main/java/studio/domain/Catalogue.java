package studio.domain;

import java.util.ArrayList;
import java.util.List;
import studio.service.AiService;
import studio.service.ExplainCodeService;
import studio.service.ReviewCodeService;
import studio.service.SummarizeService;
import studio.service.TranslateService;

/** Everything the studio sells, as a tree of categories. */
public class Catalogue {
    private final Category root = new Category("AI services");

    public static Catalogue standard() {
        Catalogue catalogue = new Catalogue();
        catalogue.root.addSubcategory("Text")
                .addService(new SummarizeService())
                .addService(new TranslateService());
        catalogue.root.addSubcategory("Code")
                .addService(new ExplainCodeService())
                .addService(new ReviewCodeService());
        return catalogue;
    }

    public Category root() { return root; }

    /** Flat list in display order, so the user can pick a service by its number. */
    public List<AiService> allServices() {
        List<AiService> found = new ArrayList<>();
        collect(root, found);
        return found;
    }

    private void collect(Category category, List<AiService> found) {
        found.addAll(category.services());
        for (Category child : category.subcategories()) collect(child, found);
    }
}
