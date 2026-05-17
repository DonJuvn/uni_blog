import { useEffect, useState } from 'react';
import { usersApi } from '../api';
import { Post } from '../types';
import PostCard from '../components/PostCard';
import ProtectedRoute from '../components/ProtectedRoute';
import { Bell } from 'lucide-react';
import toast from 'react-hot-toast';

export default function Feed() {
  const [posts, setPosts] = useState<Post[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchFeed = async () => {
      try {
        const response = await usersApi.getFeed();
        setPosts(response.data.content);
      } catch (error) {
        console.error('Failed to fetch feed:', error);
        toast.error('Failed to load feed');
      } finally {
        setLoading(false);
      }
    };

    fetchFeed();
  }, []);

  return (
    <ProtectedRoute>
      
        <div className="page-container">
          <div className="flex items-center justify-between mb-6">
            <h1 className="text-3xl font-bold flex items-center gap-3">
              <Bell className="w-8 h-8 text-purple-500" />
              <span className="gradient-text">Your Feed</span>
            </h1>
          </div>

          {loading ? (
            <div className="flex justify-center items-center h-64">
              <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
            </div>
          ) : posts.length === 0 ? (
            <div className="glass rounded-xl p-12 text-center text-gray-400">
              <Bell className="w-16 h-16 mx-auto mb-4 opacity-50" />
              <h2 className="text-xl font-semibold mb-2">No posts in your feed</h2>
              <p>Subscribe to authors to see their posts here</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {posts.map(post => (
                <PostCard key={post.id} post={post} />
              ))}
            </div>
          )}
        </div>
      
    </ProtectedRoute>
  );
}
