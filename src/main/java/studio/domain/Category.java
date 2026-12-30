package studio.domain;

import java.util.ArrayList;
import java.util.List;
import studio.service.AiService;

/** A shelf of the catalogue. It can hold services and smaller shelves. */
public class Category {
    private final String name;
    private final List<Category> subcategories = new ArrayList<>();
    private final List<AiService> services = new ArrayList<>();

    public Category(String name) { this.name = name; }

    /** The parent creates its own subcategories, so none can exist outside the catalogue. */
    public Category addSubcategory(String subcategoryName) {
        Category child = new Category(subcategoryName);
        subcategories.add(child);
        return child;
    }

    public Category addService(AiService service) {
        services.add(service);
        return this;
    }

    public String name() { return name; }

    public List<Category> subcategories() { return List.copyOf(subcategories); }

    public List<AiService> services() { return List.copyOf(services); }
}
