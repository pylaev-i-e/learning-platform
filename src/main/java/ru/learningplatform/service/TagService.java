package ru.learningplatform.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.TagDto.TagRequest;
import ru.learningplatform.dto.TagDto.TagResponse;
import ru.learningplatform.entity.Tag;
import ru.learningplatform.repository.TagRepository;

@Service
@Transactional(readOnly = true)
public class TagService {
    private final TagRepository tags;

    public TagService(TagRepository tags) {
        this.tags = tags;
    }

    public List<TagResponse> all() {
        return tags.findAll().stream().map(TagResponse::from).toList();
    }

    public TagResponse get(Long id) {
        return TagResponse.from(findTag(id));
    }

    @Transactional
    public TagResponse create(TagRequest input) {
        String name = input.name().strip();
        checkName(name);
        return TagResponse.from(tags.save(new Tag(name)));
    }

    @Transactional
    public TagResponse update(Long id, TagRequest input) {
        Tag tag = findTag(id);
        String name = input.name().strip();
        if (!name.equals(tag.getName())) {
            checkName(name);
            tag.update(name);
        }
        return TagResponse.from(tag);
    }

    @Transactional
    public void delete(Long id) {
        tags.delete(findTag(id));
    }

    private void checkName(String name) {
        if (tags.existsByName(name)) {
            throw ApiException.conflict("Тег с таким названием уже существует");
        }
    }

    private Tag findTag(Long id) {
        return tags.findById(id).orElseThrow(() -> ApiException.notFound("Тег не найден"));
    }
}
