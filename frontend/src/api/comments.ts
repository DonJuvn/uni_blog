import api from './client';
import type { Comment } from '../types';

export const commentsApi = {
  getByPost: (postId: string) =>
    api.get<Comment[]>(`/posts/${postId}/comments`),

  create: (postId: string, body: string, parentId?: string) =>
    api.post<Comment>(`/posts/${postId}/comments`, { body, parentId }),

  update: (id: string, body: string) =>
    api.put<Comment>(`/comments/${id}`, { body }),

  delete: (id: string) =>
    api.delete(`/comments/${id}`),
};
