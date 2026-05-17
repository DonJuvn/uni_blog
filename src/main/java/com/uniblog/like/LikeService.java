package com.uniblog.like;

import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.like.dto.LikeResponse;
import com.uniblog.post.Post;
import com.uniblog.post.PostRepository;
import com.uniblog.user.User;
import com.uniblog.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public LikeResponse toggleLike(UUID postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        boolean exists = likeRepository.existsByUserIdAndPostId(user.getId(), postId);

        if (exists) {
            likeRepository.deleteByUserIdAndPostId(user.getId(), postId);
            long count = likeRepository.countByPostId(postId);
            return LikeResponse.builder()
                    .liked(false)
                    .likesCount(count)
                    .build();
        } else {
            Like like = Like.builder()
                    .user(user)
                    .post(post)
                    .build();
            likeRepository.save(like);
            long count = likeRepository.countByPostId(postId);
            return LikeResponse.builder()
                    .liked(true)
                    .likesCount(count)
                    .build();
        }
    }

    public long countByPostId(UUID postId) {
        return likeRepository.countByPostId(postId);
    }

    public boolean isLikedByUser(UUID postId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return likeRepository.existsByUserIdAndPostId(user.getId(), postId);
    }
}
