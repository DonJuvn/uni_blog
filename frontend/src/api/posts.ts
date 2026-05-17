import api from './client';
import type { PostList, Post } from '../types';

export const postsApi = {
  getAll: (params?: { page?: number; size?: number; categoryId?: string; authorId?: string; tag?: string }) =>
    api.get<PostList>('/posts', { params }),

  getById: (id: string) =>
    api.get<Post>(`/posts/${id}`),

  search: (query: string, page = 0, size = 10) =>
    api.get<PostList>('/posts/search', { params: { q: query, page, size } }),

  create: (data: { title: string; content: string; categoryId?: string; coverUrl?: string; status?: string; tagNames?: string[] }) =>
    api.post<Post>('/posts', data),

  update: (id: string, data: { title?: string; content?: string; categoryId?: string; coverUrl?: string; status?: string; tagNames?: string[] }) =>
    api.put<Post>(`/posts/${id}`, data),

  delete: (id: string) =>
    api.delete(`/posts/${id}`),

  like: (id: string) =>
    api.post(`/posts/${id}/like`),
};
