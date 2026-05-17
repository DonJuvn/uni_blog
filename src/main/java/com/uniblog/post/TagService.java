package com.uniblog.post;

import com.uniblog.common.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;

    public List<Tag> getAll() {
        return tagRepository.findAll();
    }

    public Tag getById(UUID id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
    }

    @Transactional
    public Tag findOrCreateByName(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> {
                    String slug = name.toLowerCase()
                            .replaceAll("[^a-z0-9\\s-]", "")
                            .replaceAll("\\s+", "-")
                            .replaceAll("-+", "-")
                            .trim();
                    return tagRepository.save(Tag.builder()
                            .name(name)
                            .slug(slug)
                            .build());
                });
    }

    @Transactional
    public Tag findOrCreateBySlug(String slug, String name) {
        return tagRepository.findBySlug(slug)
                .orElseGet(() -> tagRepository.save(Tag.builder()
                        .name(name)
                        .slug(slug)
                        .build()));
    }

    @Transactional
    public Tag create(String name, String slug) {
        if (tagRepository.existsByName(name)) {
            throw new IllegalArgumentException("Tag with this name already exists");
        }

        if (tagRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException("Tag with this slug already exists");
        }

        Tag tag = Tag.builder()
                .name(name)
                .slug(slug)
                .build();

        return tagRepository.save(tag);
    }

    @Transactional
    public Tag update(UUID id, String name, String slug) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));

        tag.setName(name);
        tag.setSlug(slug);

        return tagRepository.save(tag);
    }

    @Transactional
    public void delete(UUID id) {
        if (!tagRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tag", "id", id);
        }
        tagRepository.deleteById(id);
    }
}
