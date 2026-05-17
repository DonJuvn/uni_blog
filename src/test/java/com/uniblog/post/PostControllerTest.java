package com.uniblog.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uniblog.post.dto.PostCreateRequest;
import com.uniblog.post.dto.PostListResponse;
import com.uniblog.post.dto.PostResponse;
import com.uniblog.post.dto.PostUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostController.class)
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PostService postService;

    @Test
    void getPosts_returns200() throws Exception {
        PostListResponse response = PostListResponse.builder()
                .content(List.of())
                .page(0)
                .size(10)
                .totalElements(0)
                .totalPages(0)
                .build();

        when(postService.getPosts(0, 10, null, null, null)).thenReturn(response);

        mockMvc.perform(get("/api/v1/posts")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createPost_authenticated_returns201() throws Exception {
        PostCreateRequest request = PostCreateRequest.builder()
                .title("Test Post")
                .content("Test content")
                .build();

        PostResponse response = PostResponse.builder()
                .id(UUID.randomUUID())
                .title("Test Post")
                .slug("test-post")
                .content("Test content")
                .status("DRAFT")
                .authorName("teacher")
                .build();

        when(postService.createPost(any(PostCreateRequest.class), anyString()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Post"))
                .andExpect(jsonPath("$.slug").value("test-post"));
    }

    @Test
    void createPost_unauthenticated_returns401() throws Exception {
        PostCreateRequest request = PostCreateRequest.builder()
                .title("Test Post")
                .content("Test content")
                .build();

        mockMvc.perform(post("/api/v1/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void searchPosts_returns200() throws Exception {
        PostListResponse response = PostListResponse.builder()
                .content(List.of())
                .page(0)
                .size(10)
                .totalElements(0)
                .totalPages(0)
                .build();

        when(postService.searchPosts("test", 0, 10)).thenReturn(response);

        mockMvc.perform(get("/api/v1/posts/search")
                        .param("q", "test")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }
}
