package com.uniblog.common.mapper;

import com.uniblog.post.Tag;
import com.uniblog.post.dto.TagResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TagMapper {

    TagResponse toTagResponse(Tag tag);
}
