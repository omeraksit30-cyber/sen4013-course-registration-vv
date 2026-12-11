package edu.sen4013.crs.repository;

import edu.sen4013.crs.domain.Section;
import java.util.Collection;
import java.util.Optional;

public interface SectionRepository {
    Optional<Section> findById(String id);

    void save(Section section);

    Collection<Section> findAll();
}
