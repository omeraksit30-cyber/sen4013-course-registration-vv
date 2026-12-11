package edu.sen4013.crs.repository;

import edu.sen4013.crs.domain.Section;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemorySectionRepository implements SectionRepository {
    private final Map<String, Section> sections = new LinkedHashMap<>();

    @Override
    public Optional<Section> findById(String id) {
        return Optional.ofNullable(id == null ? null : sections.get(id));
    }

    @Override
    public void save(Section section) {
        sections.put(section.id(), section);
    }

    @Override
    public Collection<Section> findAll() {
        return List.copyOf(sections.values());
    }
}
