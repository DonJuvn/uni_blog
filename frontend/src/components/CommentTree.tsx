import { useState } from 'react';
import { formatDistanceToNow } from 'date-fns';
import { Reply, MoreHorizontal } from 'lucide-react';
import { commentsApi } from '../api/comments';
import { useAuth } from '../context/AuthContext';
import type { Comment } from '../types';

interface CommentTreeProps {
  comments: Comment[];
  postId: string;
  onCommentAdded: () => void;
}

interface CommentItemProps {
  comment: Comment;
  postId: string;
  onCommentAdded: () => void;
  depth?: number;
}

function CommentItem({ comment, postId, onCommentAdded, depth = 0 }: CommentItemProps) {
  const { user } = useAuth();
  const [showReplyForm, setShowReplyForm] = useState(false);
  const [replyBody, setReplyBody] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmitReply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!replyBody.trim() || !user) return;

    setSubmitting(true);
    try {
      await commentsApi.create(postId, replyBody, comment.id);
      setReplyBody('');
      setShowReplyForm(false);
      onCommentAdded();
    } catch (error) {
      console.error('Failed to post reply:', error);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className={`${depth > 0 ? 'ml-8 pl-4 border-l-2 border-surface-700/50' : ''} mb-4`}>
      <div className="glass-light rounded-xl p-4">
        {/* Author Header */}
        <div className="flex items-start justify-between mb-3">
          <div className="flex items-center space-x-3">
            {comment.authorAvatarUrl ? (
              <img
                src={comment.authorAvatarUrl}
                alt={comment.authorName}
                className="w-10 h-10 rounded-full object-cover ring-2 ring-surface-700"
              />
            ) : (
              <div className="w-10 h-10 rounded-full bg-gradient-to-br from-primary-500 to-violet-500 flex items-center justify-center text-white font-semibold">
                {comment.authorName.charAt(0).toUpperCase()}
              </div>
            )}
            <div>
              <p className="font-medium text-surface-200">{comment.authorName}</p>
              <p className="text-xs text-surface-500">
                {formatDistanceToNow(new Date(comment.createdAt), { addSuffix: true })}
              </p>
            </div>
          </div>
          <button className="btn-ghost p-1">
            <MoreHorizontal className="w-5 h-5 text-surface-500" />
          </button>
        </div>

        {/* Comment Body */}
        <div className="prose-dark prose-sm mb-3">
          {comment.isDeleted ? (
            <p className="text-surface-500 italic">This comment has been deleted.</p>
          ) : (
            <p>{comment.body}</p>
          )}
        </div>

        {/* Reply Button */}
        {!comment.isDeleted && user && (
          <button
            onClick={() => setShowReplyForm(!showReplyForm)}
            className="flex items-center space-x-2 text-sm text-primary-400 hover:text-primary-300 transition-colors"
          >
            <Reply className="w-4 h-4" />
            <span>Reply</span>
          </button>
        )}

        {/* Reply Form */}
        {showReplyForm && (
          <form onSubmit={handleSubmitReply} className="mt-4 space-y-3">
            <textarea
              value={replyBody}
              onChange={(e) => setReplyBody(e.target.value)}
              placeholder="Write your reply..."
              className="input-field min-h-[80px] resize-none"
              disabled={submitting}
            />
            <div className="flex items-center space-x-2">
              <button type="submit" className="btn-primary" disabled={submitting || !replyBody.trim()}>
                {submitting ? 'Posting...' : 'Post Reply'}
              </button>
              <button
                type="button"
                onClick={() => setShowReplyForm(false)}
                className="btn-ghost"
              >
                Cancel
              </button>
            </div>
          </form>
        )}
      </div>

      {/* Child Comments */}
      {comment.childComments && comment.childComments.length > 0 && (
        <div className="mt-4 space-y-4">
          {comment.childComments.map(child => (
            <CommentItem
              key={child.id}
              comment={child}
              postId={postId}
              onCommentAdded={onCommentAdded}
              depth={depth + 1}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export default function CommentTree({ comments, postId, onCommentAdded }: CommentTreeProps) {
  if (comments.length === 0) {
    return (
      <div className="text-center py-8 text-surface-500">
        <p>No comments yet. Be the first to comment!</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {comments.map(comment => (
        <CommentItem
          key={comment.id}
          comment={comment}
          postId={postId}
          onCommentAdded={onCommentAdded}
        />
      ))}
    </div>
  );
}
