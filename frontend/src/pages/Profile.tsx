import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { usersApi, postsApi } from '../api';
import { User, Post } from '../types';
import PostCard from '../components/PostCard';
import { Calendar, User as UserIcon, FileText, Users } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import toast from 'react-hot-toast';

export default function Profile() {
  const { id: userId } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { user: currentUser } = useAuth();
  const [user, setUser] = useState<User | null>(null);
  const [posts, setPosts] = useState<Post[]>([]);
  const [loading, setLoading] = useState(true);
  const [isSubscribed, setIsSubscribed] = useState(false);
  const [subscribing, setSubscribing] = useState(false);

  const isOwnProfile = userId === 'me' || currentUser?.id === userId;

  useEffect(() => {
    const fetchData = async () => {
      try {
        const targetUserId = userId === 'me' ? currentUser?.id : userId;
        if (!targetUserId) return;

        const [userResponse, postsResponse] = await Promise.all([
          usersApi.getById(targetUserId),
          postsApi.getAll({ authorId: targetUserId })
        ]);

        const userData = userResponse.data;
        const postsData = postsResponse.data.content;

        setUser(userData);
        setPosts(postsData);
        setIsSubscribed(false);
      } catch (error) {
        console.error('Failed to fetch profile:', error);
        toast.error('Failed to load profile');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [userId, currentUser]);

  const handleSubscribe = async () => {
    if (!user) return;

    setSubscribing(true);

    try {
      await usersApi.subscribe(user.id);
      setIsSubscribed(!isSubscribed);
      toast.success(isSubscribed ? 'Unsubscribed' : 'Subscribed successfully');
    } catch (error) {
      console.error('Failed to subscribe:', error);
      toast.error('Failed to update subscription');
    } finally {
      setSubscribing(false);
    }
  };

  if (loading) {
    return (
      
        <div className="page-container flex justify-center items-center h-96">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
        </div>
      
    );
  }

  if (!user) {
    return (
      
        <div className="page-container text-center py-12">
          <h2 className="text-2xl font-bold text-gray-400">User not found</h2>
        </div>
      
    );
  }

  return (
    
      <div className="page-container">
        {/* User Info Card */}
        <div className="glass rounded-2xl p-8 mb-8">
          <div className="flex flex-col md:flex-row gap-8">
            {/* Avatar */}
            <div className="flex-shrink-0">
              {user.avatarUrl ? (
                <img
                  src={user.avatarUrl}
                  alt={user.username}
                  className="w-32 h-32 rounded-full border-4 border-purple-500/30"
                />
              ) : (
                <div className="w-32 h-32 rounded-full border-4 border-purple-500/30 bg-gradient-to-br from-purple-500 to-pink-500 flex items-center justify-center text-white text-4xl font-bold">
                  {user.username.charAt(0).toUpperCase()}
                </div>
              )}
            </div>

            {/* Info */}
            <div className="flex-grow">
              <div className="flex flex-col md:flex-row md:items-start md:justify-between gap-4 mb-4">
                <div>
                  <h1 className="text-3xl font-bold mb-2">{user.username}</h1>
                  <p className="text-gray-400">{user.email}</p>
                </div>

                <div className="flex items-center gap-3">
                  <span className={`badge-primary ${user.role === 'ADMIN' ? 'bg-red-500/20 text-red-400' : ''}`}>
                    {user.role}
                  </span>
                  {!isOwnProfile && (
                    <button
                      onClick={handleSubscribe}
                      disabled={subscribing}
                      className={`btn-primary ${isSubscribed ? 'btn-secondary' : ''}`}
                    >
                      {subscribing ? '...' : isSubscribed ? 'Unsubscribe' : 'Subscribe'}
                    </button>
                  )}
                </div>
              </div>

              {/* Stats */}
              <div className="flex flex-wrap gap-6 text-sm">
                <div className="flex items-center gap-2 text-gray-400">
                  <Calendar className="w-4 h-4" />
                  <span>Joined {new Date(user.createdAt).toLocaleDateString()}</span>
                </div>
                <div className="flex items-center gap-2 text-gray-400">
                  <FileText className="w-4 h-4" />
                  <span>{posts.length} Posts</span>
                </div>
                <div className="flex items-center gap-2 text-gray-400">
                  <Users className="w-4 h-4" />
                  <span>{user.subscribersCount || 0} Subscribers</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Posts */}
        <div className="mb-6">
          <h2 className="text-2xl font-bold mb-6">Posts by {user.username}</h2>

          {posts.length === 0 ? (
            <div className="text-center py-12 text-gray-400 glass rounded-xl">
              No posts yet
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {posts.map(post => (
                <PostCard key={post.id} post={post} />
              ))}
            </div>
          )}
        </div>
      </div>
    
  );
}
