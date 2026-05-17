import api from './client';
import type { User, PostList } from '../types';

export const usersApi = {
  getMe: () => api.get<User>('/users/me'),

  updateMe: (data: { username?: string; avatarUrl?: string }) =>
    api.put<User>('/users/me', data),

  getById: (id: string) => api.get<User>(`/users/${id}`),

  subscribe: (userId: string) => api.post(`/users/${userId}/subscribe`),

  getFeed: (page = 0, size = 10) =>
    api.get<PostList>('/users/me/feed', { params: { page, size } }),
};

export const categoriesApi = {
  getAll: () => api.get('/categories'),
  create: (data: { name: string; slug: string; description?: string }) =>
    api.post('/categories', data),
  update: (id: string, data: { name?: string; slug?: string; description?: string }) =>
    api.put(`/categories/${id}`, data),
  delete: (id: string) => api.delete(`/categories/${id}`),
};

export const notificationsApi = {
  getAll: (page = 0, size = 20) =>
    api.get('/notifications', { params: { page, size } }),
  markRead: (id: string) => api.put(`/notifications/${id}/read`),
  markAllRead: () => api.put('/notifications/read-all'),
};

export const adminApi = {
  getUsers: (page = 0, size = 20) =>
    api.get('/admin/users', { params: { page, size } }),
  changeRole: (userId: string, role: string) =>
    api.put(`/admin/users/${userId}/role`, { role }),
  toggleBan: (userId: string) => api.post(`/admin/users/${userId}/ban`),
  getStats: () => api.get('/admin/stats'),
  deletePost: (postId: string) => api.delete(`/admin/posts/${postId}`),
  deleteComment: (commentId: string) => api.delete(`/admin/comments/${commentId}`),
  exportUsers: () => api.get('/admin/export/users', { responseType: 'blob' }),
  exportPosts: () => api.get('/admin/export/posts', { responseType: 'blob' }),
};

export const storageApi = {
  upload: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post<{ url: string }>('/storage/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};
