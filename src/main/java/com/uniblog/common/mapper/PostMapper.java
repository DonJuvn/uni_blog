package com.uniblog.common.mapper;

import com.uniblog.post.Post;
import com.uniblog.post.Tag;
import com.uniblog.post.dto.PostResponse;
import com.uniblog.post.dto.TagResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PostMapper {

    @Mapping(source = "author.username", target = "authorName")
    @Mapping(source = "author.avatarUrl", target = "authorAvatarUrl")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(target = "likesCount", ignore = true)
    @Mapping(target = "commentsCount", ignore = true)
    @Mapping(target = "tags", expression = "java(mapTags(post.getTags()))")
    PostResponse toPostResponse(Post post);

    default List<TagResponse> mapTags(Set<Tag> tags) {
        if (tags == null) return List.of();
        return tags.stream()
                .map(tag -> new TagResponse(tag.getId(), tag.getName(), tag.getSlug()))
                .collect(Collectors.toList());
    }
}
