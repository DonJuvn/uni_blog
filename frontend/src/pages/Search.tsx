import { useEffect, useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { postsApi } from '../api';
import { Post } from '../types';
import PostCard from '../components/PostCard';
import { Search as SearchIcon, X } from 'lucide-react';
import toast from 'react-hot-toast';

export default function Search() {
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();
  const [query, setQuery] = useState(searchParams.get('q') || '');
  const [tagFilter, setTagFilter] = useState(searchParams.get('tag') || '');
  const [categoryFilter, setCategoryFilter] = useState(searchParams.get('category') || '');
  const [results, setResults] = useState<Post[]>([]);
  const [loading, setLoading] = useState(false);
  const [debouncedQuery, setDebouncedQuery] = useState(query);

  // Debounce search input
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(query);
    }, 300);

    return () => clearTimeout(timer);
  }, [query]);

  // Perform search when debounced query or filters change
  useEffect(() => {
    const performSearch = async () => {
      setLoading(true);

      try {
        let response;
        if (debouncedQuery) {
          response = await postsApi.search(debouncedQuery);
        } else {
          const searchParams: Record<string, string> = {};
          if (tagFilter) searchParams.tag = tagFilter;
          if (categoryFilter) searchParams.categoryId = categoryFilter;
          response = await postsApi.getAll(searchParams);
        }
        setResults(response.data.content);
      } catch (error) {
        console.error('Search failed:', error);
        toast.error('Search failed');
        setResults([]);
      } finally {
        setLoading(false);
      }
    };

    // Update URL params
    const params: Record<string, string> = {};
    if (debouncedQuery) params.q = debouncedQuery;
    if (tagFilter) params.tag = tagFilter;
    if (categoryFilter) params.category = categoryFilter;
    setSearchParams(params);

    performSearch();
  }, [debouncedQuery, tagFilter, categoryFilter]);

  const clearTagFilter = () => {
    setTagFilter('');
  };

  const clearCategoryFilter = () => {
    setCategoryFilter('');
  };

  return (
    
      <div className="page-container">
        {/* Search Header */}
        <div className="glass rounded-2xl p-8 mb-8">
          <h1 className="text-3xl font-bold mb-6">
            <span className="gradient-text">Search Posts</span>
          </h1>

          {/* Search Input */}
          <div className="relative mb-6">
            <SearchIcon className="absolute left-4 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              className="input-field pl-12"
              placeholder="Search by title, content, or author..."
            />
          </div>

          {/* Active Filters */}
          {(tagFilter || categoryFilter) && (
            <div className="flex flex-wrap gap-2">
              {tagFilter && (
                <span className="badge-green flex items-center gap-2">
                  Tag: {tagFilter}
                  <button
                    onClick={clearTagFilter}
                    className="hover:text-red-400 transition-colors"
                  >
                    <X className="w-3 h-3" />
                  </button>
                </span>
              )}
              {categoryFilter && (
                <span className="badge-primary flex items-center gap-2">
                  Category: {categoryFilter}
                  <button
                    onClick={clearCategoryFilter}
                    className="hover:text-red-400 transition-colors"
                  >
                    <X className="w-3 h-3" />
                  </button>
                </span>
              )}
            </div>
          )}
        </div>

        {/* Results */}
        <div>
          <h2 className="text-xl font-semibold mb-6">
            {loading ? 'Searching...' : `${results.length} result${results.length !== 1 ? 's' : ''} found`}
          </h2>

          {loading ? (
            <div className="flex justify-center items-center h-64">
              <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
            </div>
          ) : results.length === 0 ? (
            <div className="glass rounded-xl p-12 text-center text-gray-400">
              <SearchIcon className="w-16 h-16 mx-auto mb-4 opacity-50" />
              <h2 className="text-xl font-semibold mb-2">No results found</h2>
              <p>Try adjusting your search or filters</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {results.map(post => (
                <PostCard key={post.id} post={post} />
              ))}
            </div>
          )}
        </div>
      </div>
    
  );
}
