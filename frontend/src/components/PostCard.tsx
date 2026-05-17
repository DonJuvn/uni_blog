import { Link } from 'react-router-dom';
import { Eye, Heart, MessageCircle, Clock } from 'lucide-react';
import type { Post } from '../types';
import TagBadge from './TagBadge';

interface PostCardProps {
  post: Post;
  compact?: boolean;
}

export default function PostCard({ post, compact = false }: PostCardProps) {
  const excerpt = post.content.length > 150 ? post.content.slice(0, 150) + '...' : post.content;
  const timeAgo = new Date(post.publishedAt || post.createdAt).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric'
  });

  return (
    <Link
      to={`/posts/${post.id}`}
      className={`card block group transition-all duration-300 hover:scale-[1.02] hover:border-primary-500/30 ${
        compact ? 'p-4' : 'p-6'
      }`}
    >
      {/* Cover Image */}
      {post.coverUrl && !compact && (
        <div className="mb-4 overflow-hidden rounded-xl">
          <img
            src={post.coverUrl}
            alt={post.title}
            className="w-full h-48 object-cover transition-transform duration-300 group-hover:scale-105"
          />
        </div>
      )}

      {/* Category Badge */}
      {post.categoryName && (
        <span className="inline-block mb-3 badge-primary">
          {post.categoryName}
        </span>
      )}

      {/* Title */}
      <h3 className={`font-bold text-surface-100 mb-2 line-clamp-2 group-hover:text-primary-400 transition-colors ${
        compact ? 'text-lg' : 'text-xl'
      }`}>
        {post.title}
      </h3>

      {/* Author Info */}
      <div className="flex items-center space-x-3 mb-3">
        {post.authorAvatarUrl ? (
          <img
            src={post.authorAvatarUrl}
            alt={post.authorName}
            className="w-8 h-8 rounded-full object-cover ring-2 ring-surface-700"
          />
        ) : (
          <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-500 to-violet-500 flex items-center justify-center text-white text-sm font-semibold">
            {post.authorName.charAt(0).toUpperCase()}
          </div>
        )}
        <div>
          <p className="text-sm font-medium text-surface-300">{post.authorName}</p>
          <p className="text-xs text-surface-500 flex items-center space-x-1">
            <Clock className="w-3 h-3" />
            <span>{timeAgo}</span>
          </p>
        </div>
      </div>

      {/* Excerpt */}
      {!compact && (
        <p className="text-surface-400 text-sm mb-4 line-clamp-3">
          {excerpt}
        </p>
      )}

      {/* Tags */}
      {post.tags && post.tags.length > 0 && (
        <div className="flex flex-wrap gap-2 mb-4">
          {post.tags.slice(0, 3).map(tag => (
            <TagBadge key={tag.id} tag={tag} />
          ))}
          {post.tags.length > 3 && (
            <span className="text-xs text-surface-500">+{post.tags.length - 3} more</span>
          )}
        </div>
      )}

      {/* Stats */}
      <div className="flex items-center space-x-4 text-sm text-surface-500">
        <div className="flex items-center space-x-1">
          <Eye className="w-4 h-4" />
          <span>{post.viewsCount}</span>
        </div>
        <div className="flex items-center space-x-1">
          <Heart className="w-4 h-4" />
          <span>{post.likesCount}</span>
        </div>
        <div className="flex items-center space-x-1">
          <MessageCircle className="w-4 h-4" />
          <span>{post.commentsCount}</span>
        </div>
      </div>
    </Link>
  );
}
