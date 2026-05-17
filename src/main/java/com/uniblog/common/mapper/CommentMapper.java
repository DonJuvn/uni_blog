package com.uniblog.common.mapper;

import com.uniblog.comment.Comment;
import com.uniblog.comment.dto.CommentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(source = "author.username", target = "authorName")
    @Mapping(source = "author.avatarUrl", target = "authorAvatarUrl")
    @Mapping(source = "parent.id", target = "parentId")
    @Mapping(target = "childComments", ignore = true)
    CommentResponse toCommentResponse(Comment comment);

    List<CommentResponse> toCommentResponseList(List<Comment> comments);
}
