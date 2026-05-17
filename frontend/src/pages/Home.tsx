import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { postsApi, categoriesApi } from '../api';
import { Post, Category, Tag } from '../types';
import PostCard from '../components/PostCard';
import TagBadge from '../components/TagBadge';
import { TrendingUp, Clock } from 'lucide-react';
import toast from 'react-hot-toast';

export default function Home() {
  const navigate = useNavigate();
  const [posts, setPosts] = useState<Post[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [popularTags, setPopularTags] = useState<Tag[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [postsResponse, categoriesResponse] = await Promise.all([
          postsApi.getAll(),
          categoriesApi.getAll()
        ]);
        const postsData = postsResponse.data.content;
        const categoriesData = categoriesResponse.data;
        setPosts(postsData);
        setCategories(categoriesData);

        // Extract popular tags from posts
        const allTags = postsData.flatMap(post => post.tags);
        const tagCounts = allTags.reduce((acc, tag) => {
          acc[tag.name] = (acc[tag.name] || 0) + 1;
          return acc;
        }, {} as Record<string, number>);

        const sortedTags = Object.entries(tagCounts)
          .sort((a, b) => b[1] - a[1])
          .slice(0, 10)
          .map(([name, count]) => ({ name, slug: name, id: name }));

        setPopularTags(sortedTags);
      } catch (error) {
        console.error('Failed to fetch data:', error);
        toast.error('Failed to load data');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  return (
    
      <div className="page-container">
        {/* Hero Section */}
        <div className="relative overflow-hidden rounded-2xl glass p-12 mb-8">
          <div className="absolute inset-0 bg-gradient-to-r from-purple-500/20 via-pink-500/20 to-blue-500/20 blur-3xl"></div>
          <div className="relative z-10 text-center">
            <h1 className="text-5xl md:text-6xl font-bold mb-4">
              <span className="gradient-text">Welcome to UniVector</span>
            </h1>
            <p className="text-xl text-gray-300 mb-8">
              A university blogging platform
            </p>
            <button
              onClick={() => navigate('/feed')}
              className="btn-primary"
            >
              Explore Feed
            </button>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
          {/* Main Content */}
          <div className="lg:col-span-3">
            <div className="flex items-center justify-between mb-6">
              <h2 className="text-2xl font-bold flex items-center gap-2">
                <Clock className="w-6 h-6" />
                Latest Posts
              </h2>
            </div>

            {loading ? (
              <div className="flex justify-center items-center h-64">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
              </div>
            ) : posts.length === 0 ? (
              <div className="text-center py-12 text-gray-400">
                No posts yet. Be the first to create one!
              </div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {posts.map(post => (
                  <PostCard key={post.id} post={post} />
                ))}
              </div>
            )}
          </div>

          {/* Sidebar */}
          <div className="lg:col-span-1">
            <div className="sticky top-4 space-y-6">
              {/* Categories */}
              <div className="glass rounded-xl p-6">
                <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                  <TrendingUp className="w-5 h-5" />
                  Categories
                </h3>
                <div className="space-y-2">
                  {categories.map(category => (
                    <button
                      key={category.id}
                      onClick={() => navigate(`/search?category=${category.id}`)}
                      className="w-full text-left px-3 py-2 rounded-lg hover:bg-white/10 transition-colors text-gray-300 hover:text-white"
                    >
                      {category.name}
                    </button>
                  ))}
                </div>
              </div>

              {/* Popular Tags */}
              <div className="glass rounded-xl p-6">
                <h3 className="text-lg font-semibold mb-4">Popular Tags</h3>
                <div className="flex flex-wrap gap-2">
                  {popularTags.map(tag => (
                    <button
                      key={tag.id}
                      onClick={() => navigate(`/search?tag=${tag.name}`)}
                    >
                      <TagBadge tag={tag} />
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    
  );
}
