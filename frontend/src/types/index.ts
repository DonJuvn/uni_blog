export interface User {
  id: string;
  email: string;
  username: string;
  role: 'STUDENT' | 'TEACHER' | 'MODERATOR' | 'ADMIN';
  avatarUrl: string | null;
  isVerified: boolean;
  isBanned: boolean;
  createdAt: string;
  postsCount?: number;
  subscribersCount?: number;
}

export interface Post {
  id: string;
  title: string;
  slug: string;
  content: string;
  coverUrl: string | null;
  status: 'DRAFT' | 'PUBLISHED' | 'SCHEDULED';
  viewsCount: number;
  likesCount: number;
  commentsCount: number;
  authorName: string;
  authorAvatarUrl: string | null;
  categoryId: string | null;
  categoryName: string | null;
  tags: Tag[];
  publishedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface PostList {
  content: Post[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Category {
  id: string;
  name: string;
  slug: string;
  description: string | null;
  createdAt: string;
}

export interface Tag {
  id: string;
  name: string;
  slug: string;
}

export interface Comment {
  id: string;
  body: string;
  isDeleted: boolean;
  authorName: string;
  authorAvatarUrl: string | null;
  parentId: string | null;
  childComments: Comment[];
  createdAt: string;
  updatedAt: string;
}

export interface Notification {
  id: string;
  type: 'COMMENT' | 'LIKE' | 'FOLLOW' | 'SYSTEM';
  payload: string | null;
  isRead: boolean;
  createdAt: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  username: string;
  role: string;
}

export interface Stats {
  totalUsers: number;
  totalPosts: number;
  totalComments: number;
  totalLikes: number;
  publishedPosts: number;
  draftPosts: number;
}
