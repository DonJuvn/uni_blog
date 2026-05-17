package com.uniblog.common.mapper;

import com.uniblog.comment.Comment;
import com.uniblog.comment.dto.CommentResponse;
import com.uniblog.user.User;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-18T02:21:16+0500",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.2 (Homebrew)"
)
@Component
public class CommentMapperImpl implements CommentMapper {

    @Override
    public CommentResponse toCommentResponse(Comment comment) {
        if ( comment == null ) {
            return null;
        }

        CommentResponse.CommentResponseBuilder commentResponse = CommentResponse.builder();

        commentResponse.authorName( commentAuthorUsername( comment ) );
        commentResponse.authorAvatarUrl( commentAuthorAvatarUrl( comment ) );
        commentResponse.parentId( commentParentId( comment ) );
        commentResponse.id( comment.getId() );
        commentResponse.body( comment.getBody() );
        if ( comment.getIsDeleted() != null ) {
            commentResponse.isDeleted( comment.getIsDeleted() );
        }
        commentResponse.createdAt( comment.getCreatedAt() );
        commentResponse.updatedAt( comment.getUpdatedAt() );

        return commentResponse.build();
    }

    @Override
    public List<CommentResponse> toCommentResponseList(List<Comment> comments) {
        if ( comments == null ) {
            return null;
        }

        List<CommentResponse> list = new ArrayList<CommentResponse>( comments.size() );
        for ( Comment comment : comments ) {
            list.add( toCommentResponse( comment ) );
        }

        return list;
    }

    private String commentAuthorUsername(Comment comment) {
        User author = comment.getAuthor();
        if ( author == null ) {
            return null;
        }
        return author.getUsername();
    }

    private String commentAuthorAvatarUrl(Comment comment) {
        User author = comment.getAuthor();
        if ( author == null ) {
            return null;
        }
        return author.getAvatarUrl();
    }

    private UUID commentParentId(Comment comment) {
        Comment parent = comment.getParent();
        if ( parent == null ) {
            return null;
        }
        return parent.getId();
    }
}
