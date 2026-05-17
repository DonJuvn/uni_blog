package com.uniblog.common.mapper;

import com.uniblog.post.Category;
import com.uniblog.post.Post;
import com.uniblog.post.dto.PostResponse;
import com.uniblog.user.User;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-18T02:21:16+0500",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.2 (Homebrew)"
)
@Component
public class PostMapperImpl implements PostMapper {

    @Override
    public PostResponse toPostResponse(Post post) {
        if ( post == null ) {
            return null;
        }

        PostResponse.PostResponseBuilder postResponse = PostResponse.builder();

        postResponse.authorName( postAuthorUsername( post ) );
        postResponse.authorAvatarUrl( postAuthorAvatarUrl( post ) );
        postResponse.categoryId( postCategoryId( post ) );
        postResponse.categoryName( postCategoryName( post ) );
        postResponse.id( post.getId() );
        postResponse.title( post.getTitle() );
        postResponse.slug( post.getSlug() );
        postResponse.content( post.getContent() );
        postResponse.coverUrl( post.getCoverUrl() );
        if ( post.getStatus() != null ) {
            postResponse.status( post.getStatus().name() );
        }
        postResponse.viewsCount( post.getViewsCount() );
        postResponse.publishedAt( post.getPublishedAt() );
        postResponse.createdAt( post.getCreatedAt() );
        postResponse.updatedAt( post.getUpdatedAt() );

        postResponse.tags( mapTags(post.getTags()) );

        return postResponse.build();
    }

    private String postAuthorUsername(Post post) {
        User author = post.getAuthor();
        if ( author == null ) {
            return null;
        }
        return author.getUsername();
    }

    private String postAuthorAvatarUrl(Post post) {
        User author = post.getAuthor();
        if ( author == null ) {
            return null;
        }
        return author.getAvatarUrl();
    }

    private UUID postCategoryId(Post post) {
        Category category = post.getCategory();
        if ( category == null ) {
            return null;
        }
        return category.getId();
    }

    private String postCategoryName(Post post) {
        Category category = post.getCategory();
        if ( category == null ) {
            return null;
        }
        return category.getName();
    }
}
