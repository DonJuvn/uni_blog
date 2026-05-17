import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { postsApi, commentsApi } from '../api';
import { Post, Comment } from '../types';
import CommentTree from '../components/CommentTree';
import ProtectedRoute from '../components/ProtectedRoute';
import { Heart, Eye, MessageCircle, Edit3, Trash2, Calendar, User } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import toast from 'react-hot-toast';
import ReactMarkdown from 'react-markdown';

export default function PostDetail() {
  const { id: postId } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [post, setPost] = useState<Post | null>(null);
  const [comments, setComments] = useState<Comment[]>([]);
  const [loading, setLoading] = useState(true);
  const [isLiked, setIsLiked] = useState(false);
  const { user, isAdmin } = useAuth();

  useEffect(() => {
    const fetchData = async () => {
      if (!postId) return;

      try {
        const [postResponse, commentsResponse] = await Promise.all([
          postsApi.getById(postId),
          commentsApi.getByPost(postId)
        ]);
        const postData = postResponse.data;
        const commentsData = commentsResponse.data;
        setPost(postData);
        setComments(commentsData);
        setIsLiked(false);
      } catch (error) {
        console.error('Failed to fetch post:', error);
        toast.error('Failed to load post');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [postId]);

  const handleLike = async () => {
    if (!post) return;

    try {
      await postsApi.like(post.id);
      setIsLiked(!isLiked);
      setPost({
        ...post,
        likesCount: isLiked ? post.likesCount - 1 : post.likesCount + 1
      });
    } catch (error) {
      console.error('Failed to like post:', error);
      toast.error('Failed to like post');
    }
  };

  const handleDelete = async () => {
    if (!post) return;

    if (window.confirm('Are you sure you want to delete this post?')) {
      try {
        await postsApi.delete(post.id);
        toast.success('Post deleted successfully');
        navigate('/');
      } catch (error) {
        console.error('Failed to delete post:', error);
        toast.error('Failed to delete post');
      }
    }
  };

  const handleEdit = () => {
    if (!post) return;
    navigate(`/create-post?edit=${post.id}`);
  };

  if (loading) {
    return (
      
        <div className="page-container flex justify-center items-center h-96">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
        </div>
      
    );
  }

  if (!post) {
    return (
      
        <div className="page-container text-center py-12">
          <h2 className="text-2xl font-bold text-gray-400">Post not found</h2>
        </div>
      
    );
  }

  const isOwner = user?.username === post.authorName;
  const canEdit = isOwner || isAdmin;

  return (
    
      <div className="page-container">
        <div className="glass rounded-2xl overflow-hidden mb-8">
          {/* Cover Image */}
          {post.coverUrl && (
            <div className="w-full h-64 md:h-96 overflow-hidden">
              <img
                src={post.coverUrl}
                alt={post.title}
                className="w-full h-full object-cover"
              />
            </div>
          )}

          <div className="p-8">
            {/* Title and Meta */}
            <div className="mb-6">
              <div className="flex items-center gap-3 mb-4">
                {post.categoryName && (
                  <span className="badge-primary">{post.categoryName}</span>
                )}
                {post.status === 'DRAFT' && (
                  <span className="badge-yellow">Draft</span>
                )}
              </div>

              <h1 className="text-4xl font-bold mb-4">{post.title}</h1>

              {/* Author Info */}
              <div className="flex items-center gap-4 mb-4">
                {post.authorAvatarUrl && (
                  <img
                    src={post.authorAvatarUrl}
                    alt={post.authorName}
                    className="w-10 h-10 rounded-full"
                  />
                )}
                <div className="flex items-center gap-4 text-sm text-gray-400">
                  <span className="flex items-center gap-1">
                    <User className="w-4 h-4" />
                    {post.authorName}
                  </span>
                  <span className="flex items-center gap-1">
                    <Calendar className="w-4 h-4" />
                    {new Date(post.createdAt).toLocaleDateString()}
                  </span>
                </div>
              </div>

              {/* Tags */}
              {post.tags.length > 0 && (
                <div className="flex flex-wrap gap-2">
                  {post.tags.map(tag => (
                    <span key={tag.id} className="badge-green text-sm">
                      #{tag.name}
                    </span>
                  ))}
                </div>
              )}
            </div>

            {/* Stats Bar */}
            <div className="flex items-center justify-between py-4 border-t border-b border-white/10 mb-6">
              <div className="flex items-center gap-6">
                <button
                  onClick={handleLike}
                  className={`flex items-center gap-2 transition-colors ${
                    isLiked ? 'text-red-500' : 'text-gray-400 hover:text-red-500'
                  }`}
                >
                  <Heart className={`w-5 h-5 ${isLiked ? 'fill-current' : ''}`} />
                  <span>{post.likesCount}</span>
                </button>

                <span className="flex items-center gap-2 text-gray-400">
                  <Eye className="w-5 h-5" />
                  <span>{post.viewsCount}</span>
                </span>

                <span className="flex items-center gap-2 text-gray-400">
                  <MessageCircle className="w-5 h-5" />
                  <span>{comments.length}</span>
                </span>
              </div>

              {/* Action Buttons */}
              {canEdit && (
                <div className="flex items-center gap-2">
                  <button
                    onClick={handleEdit}
                    className="btn-ghost flex items-center gap-2"
                  >
                    <Edit3 className="w-4 h-4" />
                    Edit
                  </button>
                  <button
                    onClick={handleDelete}
                    className="btn-danger flex items-center gap-2"
                  >
                    <Trash2 className="w-4 h-4" />
                    Delete
                  </button>
                </div>
              )}
            </div>

            {/* Content */}
            <div className="prose-dark max-w-none">
              <ReactMarkdown>{post.content}</ReactMarkdown>
            </div>
          </div>
        </div>

        {/* Comments Section */}
        <div className="glass rounded-2xl p-8">
          <h2 className="text-2xl font-bold mb-6">Comments</h2>
          <CommentTree
            postId={post.id}
            comments={comments}
            onCommentAdded={() => {
              // Refresh comments when a new one is added
              commentsApi.getByPost(post.id).then(res => {
                setComments(res.data);
              });
            }}
          />
        </div>
      </div>
    
  );
}
