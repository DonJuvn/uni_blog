import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { postsApi, categoriesApi, storageApi } from '../api';
import { Post, Category } from '../types';
import ProtectedRoute from '../components/ProtectedRoute';
import { useAuth } from '../context/AuthContext';
import { ImagePlus, X } from 'lucide-react';
import toast from 'react-hot-toast';

export default function CreatePost() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const editId = searchParams.get('edit');
  const { user } = useAuth();
  const [loading, setLoading] = useState(false);
  const [uploadingImage, setUploadingImage] = useState(false);
  const [categories, setCategories] = useState<Category[]>([]);

  const [formData, setFormData] = useState({
    title: '',
    content: '',
    categoryId: '',
    tags: '',
    coverImage: '',
    status: 'DRAFT' as 'DRAFT' | 'PUBLISHED'
  });

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await categoriesApi.getAll();
        setCategories(response.data);
      } catch (error) {
        console.error('Failed to fetch categories:', error);
      }
    };

    fetchCategories();

    // Load post data if editing
    if (editId) {
      const loadPost = async () => {
        try {
          const response = await postsApi.getById(editId);
          const post = response.data;
          setFormData({
            title: post.title,
            content: post.content,
            categoryId: post.categoryId || '',
            tags: post.tags.map(tag => tag.name).join(', '),
            coverImage: post.coverUrl || '',
            status: post.status === 'PUBLISHED' ? 'PUBLISHED' : 'DRAFT'
          });
        } catch (error) {
          console.error('Failed to load post:', error);
          toast.error('Failed to load post');
        }
      };

      loadPost();
    }
  }, [editId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!formData.title.trim() || !formData.content.trim()) {
      toast.error('Title and content are required');
      return;
    }

    if (!formData.categoryId) {
      toast.error('Please select a category');
      return;
    }

    setLoading(true);

    try {
      const postData = {
        title: formData.title,
        content: formData.content,
        categoryId: formData.categoryId,
        tagNames: formData.tags.split(',').map(t => t.trim()).filter(t => t),
        coverUrl: formData.coverImage,
        status: formData.status
      };

      let result;
      if (editId) {
        const response = await postsApi.update(editId, postData);
        result = response.data;
        toast.success('Post updated successfully');
      } else {
        const response = await postsApi.create(postData);
        result = response.data;
        toast.success('Post created successfully');
      }

      navigate(`/posts/${result.id}`);
    } catch (error: any) {
      console.error('Failed to save post:', error);
      toast.error(error.message || 'Failed to save post');
    } finally {
      setLoading(false);
    }
  };

  const handleImageUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploadingImage(true);

    try {
      const response = await storageApi.upload(file);
      setFormData({ ...formData, coverImage: response.data.url });
      toast.success('Image uploaded successfully');
    } catch (error) {
      console.error('Failed to upload image:', error);
      toast.error('Failed to upload image');
    } finally {
      setUploadingImage(false);
    }
  };

  const removeCoverImage = () => {
    setFormData({ ...formData, coverImage: '' });
  };

  return (
    <ProtectedRoute roles={['TEACHER', 'ADMIN']}>
      
        <div className="page-container">
          <div className="glass rounded-2xl p-8">
            <h1 className="text-3xl font-bold mb-6">
              <span className="gradient-text">{editId ? 'Edit Post' : 'Create New Post'}</span>
            </h1>

            <form onSubmit={handleSubmit} className="space-y-6">
              {/* Title */}
              <div>
                <label className="block text-sm font-medium text-gray-300 mb-2">
                  Title
                </label>
                <input
                  type="text"
                  value={formData.title}
                  onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                  className="input-field"
                  placeholder="Enter post title"
                  required
                />
              </div>

              {/* Category */}
              <div>
                <label className="block text-sm font-medium text-gray-300 mb-2">
                  Category
                </label>
                <select
                  value={formData.categoryId}
                  onChange={(e) => setFormData({ ...formData, categoryId: e.target.value })}
                  className="input-field"
                  required
                >
                  <option value="">Select a category</option>
                  {categories.map(category => (
                    <option key={category.id} value={category.id}>
                      {category.name}
                    </option>
                  ))}
                </select>
              </div>

              {/* Tags */}
              <div>
                <label className="block text-sm font-medium text-gray-300 mb-2">
                  Tags (comma-separated)
                </label>
                <input
                  type="text"
                  value={formData.tags}
                  onChange={(e) => setFormData({ ...formData, tags: e.target.value })}
                  className="input-field"
                  placeholder="e.g., programming, tutorial, javascript"
                />
              </div>

              {/* Cover Image */}
              <div>
                <label className="block text-sm font-medium text-gray-300 mb-2">
                  Cover Image
                </label>
                <div className="space-y-4">
                  {formData.coverImage ? (
                    <div className="relative group">
                      <img
                        src={formData.coverImage}
                        alt="Cover"
                        className="w-full h-48 object-cover rounded-lg"
                      />
                      <button
                        type="button"
                        onClick={removeCoverImage}
                        className="absolute top-2 right-2 btn-danger p-2 opacity-0 group-hover:opacity-100 transition-opacity"
                      >
                        <X className="w-4 h-4" />
                      </button>
                    </div>
                  ) : (
                    <div className="border-2 border-dashed border-white/20 rounded-lg p-8 text-center">
                      <label className="cursor-pointer">
                        <div className="flex flex-col items-center gap-2">
                          <ImagePlus className="w-8 h-8 text-gray-400" />
                          <span className="text-gray-400">
                            {uploadingImage ? 'Uploading...' : 'Click to upload cover image'}
                          </span>
                        </div>
                        <input
                          type="file"
                          accept="image/*"
                          onChange={handleImageUpload}
                          className="hidden"
                          disabled={uploadingImage}
                        />
                      </label>
                    </div>
                  )}
                </div>
              </div>

              {/* Content */}
              <div>
                <label className="block text-sm font-medium text-gray-300 mb-2">
                  Content (Markdown supported)
                </label>
                <textarea
                  value={formData.content}
                  onChange={(e) => setFormData({ ...formData, content: e.target.value })}
                  className="input-field min-h-[400px] font-mono"
                  placeholder="Write your post content here..."
                  required
                />
              </div>

              {/* Status */}
              <div>
                <label className="block text-sm font-medium text-gray-300 mb-2">
                  Status
                </label>
                <div className="flex gap-4">
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="radio"
                      value="DRAFT"
                      checked={formData.status === 'DRAFT'}
                      onChange={(e) => setFormData({ ...formData, status: e.target.value as 'DRAFT' | 'PUBLISHED' })}
                      className="w-4 h-4"
                    />
                    <span>Draft</span>
                  </label>
                  <label className="flex items-center gap-2 cursor-pointer">
                    <input
                      type="radio"
                      value="PUBLISHED"
                      checked={formData.status === 'PUBLISHED'}
                      onChange={(e) => setFormData({ ...formData, status: e.target.value as 'DRAFT' | 'PUBLISHED' })}
                      className="w-4 h-4"
                    />
                    <span>Published</span>
                  </label>
                </div>
              </div>

              {/* Submit */}
              <div className="flex gap-4">
                <button
                  type="submit"
                  disabled={loading}
                  className="btn-primary"
                >
                  {loading ? 'Saving...' : editId ? 'Update Post' : 'Create Post'}
                </button>
                <button
                  type="button"
                  onClick={() => navigate('/feed')}
                  className="btn-secondary"
                >
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      
    </ProtectedRoute>
  );
}
