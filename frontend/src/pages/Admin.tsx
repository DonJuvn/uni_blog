import { useEffect, useState } from 'react';
import { adminApi, categoriesApi } from '../api';
import { User, Category, Stats } from '../types';
import ProtectedRoute from '../components/ProtectedRoute';
import { Users, BarChart3, FolderOpen, Shield, Ban, Check, MessageCircle, Heart, FileText } from 'lucide-react';
import toast from 'react-hot-toast';

export default function Admin() {
  const [activeTab, setActiveTab] = useState<'users' | 'stats' | 'categories'>('stats');
  const [users, setUsers] = useState<User[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [stats, setStats] = useState<Stats | null>(null);
  const [loading, setLoading] = useState(true);
  const [newCategoryName, setNewCategoryName] = useState('');

  useEffect(() => {
    fetchData();
  }, [activeTab]);

  const fetchData = async () => {
    setLoading(true);

    try {
      if (activeTab === 'users') {
        const usersResponse = await adminApi.getUsers();
        setUsers(usersResponse.data);
      } else if (activeTab === 'stats') {
        const statsResponse = await adminApi.getStats();
        setStats(statsResponse.data);
      } else if (activeTab === 'categories') {
        const categoriesResponse = await categoriesApi.getAll();
        setCategories(categoriesResponse.data);
      }
    } catch (error) {
      console.error('Failed to fetch admin data:', error);
      toast.error('Failed to load data');
    } finally {
      setLoading(false);
    }
  };

  const handleRoleChange = async (userId: string, newRole: 'STUDENT' | 'TEACHER' | 'ADMIN') => {
    try {
      await adminApi.changeRole(userId, newRole);
      setUsers(users.map(u => u.id === userId ? { ...u, role: newRole } : u));
      toast.success('User role updated');
    } catch (error) {
      console.error('Failed to change role:', error);
      toast.error('Failed to change role');
    }
  };

  const handleBanUser = async (userId: string, isBanned: boolean) => {
    try {
      await adminApi.toggleBan(userId);
      setUsers(users.map(u => u.id === userId ? { ...u, isBanned: !isBanned } : u));
      toast.success(isBanned ? 'User unbanned' : 'User banned');
    } catch (error) {
      console.error('Failed to ban user:', error);
      toast.error('Failed to update user status');
    }
  };

  const handleCreateCategory = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!newCategoryName.trim()) {
      toast.error('Category name is required');
      return;
    }

    try {
      const slug = newCategoryName.toLowerCase().replace(/\s+/g, '-');
      const response = await categoriesApi.create({ name: newCategoryName, slug });
      const newCategory = response.data;
      setCategories([...categories, newCategory]);
      setNewCategoryName('');
      toast.success('Category created');
    } catch (error) {
      console.error('Failed to create category:', error);
      toast.error('Failed to create category');
    }
  };

  const handleDeleteCategory = async (categoryId: string) => {
    if (window.confirm('Are you sure you want to delete this category?')) {
      try {
        await categoriesApi.delete(categoryId);
        setCategories(categories.filter(c => c.id !== categoryId));
        toast.success('Category deleted');
      } catch (error) {
        console.error('Failed to delete category:', error);
        toast.error('Failed to delete category');
      }
    }
  };

  return (
    <ProtectedRoute roles={['ADMIN', 'MODERATOR']}>
      
        <div className="page-container">
          <h1 className="text-3xl font-bold mb-8">
            <span className="gradient-text">Admin Dashboard</span>
          </h1>

          {/* Tabs */}
          <div className="flex gap-2 mb-8 border-b border-white/10 pb-4">
            <button
              onClick={() => setActiveTab('stats')}
              className={`flex items-center gap-2 px-4 py-2 rounded-lg transition-colors ${
                activeTab === 'stats' ? 'btn-primary' : 'btn-ghost'
              }`}
            >
              <BarChart3 className="w-5 h-5" />
              Stats
            </button>
            <button
              onClick={() => setActiveTab('users')}
              className={`flex items-center gap-2 px-4 py-2 rounded-lg transition-colors ${
                activeTab === 'users' ? 'btn-primary' : 'btn-ghost'
              }`}
            >
              <Users className="w-5 h-5" />
              Users
            </button>
            <button
              onClick={() => setActiveTab('categories')}
              className={`flex items-center gap-2 px-4 py-2 rounded-lg transition-colors ${
                activeTab === 'categories' ? 'btn-primary' : 'btn-ghost'
              }`}
            >
              <FolderOpen className="w-5 h-5" />
              Categories
            </button>
          </div>

          {/* Stats Tab */}
          {activeTab === 'stats' && (
            <div>
              {loading ? (
                <div className="flex justify-center items-center h-64">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
                </div>
              ) : stats ? (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                  <div className="glass rounded-xl p-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-gray-400 text-sm">Total Users</p>
                        <p className="text-3xl font-bold">{stats.totalUsers}</p>
                      </div>
                      <Users className="w-10 h-10 text-purple-500" />
                    </div>
                  </div>

                  <div className="glass rounded-xl p-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-gray-400 text-sm">Total Posts</p>
                        <p className="text-3xl font-bold">{stats.totalPosts}</p>
                      </div>
                      <FolderOpen className="w-10 h-10 text-blue-500" />
                    </div>
                  </div>

                  <div className="glass rounded-xl p-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-gray-400 text-sm">Total Comments</p>
                        <p className="text-3xl font-bold">{stats.totalComments}</p>
                      </div>
                      <MessageCircle className="w-10 h-10 text-green-500" />
                    </div>
                  </div>

                  <div className="glass rounded-xl p-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-gray-400 text-sm">Total Likes</p>
                        <p className="text-3xl font-bold">{stats.totalLikes}</p>
                      </div>
                      <Heart className="w-10 h-10 text-red-500" />
                    </div>
                  </div>

                  <div className="glass rounded-xl p-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-gray-400 text-sm">Published Posts</p>
                        <p className="text-3xl font-bold">{stats.publishedPosts}</p>
                      </div>
                      <Check className="w-10 h-10 text-green-500" />
                    </div>
                  </div>

                  <div className="glass rounded-xl p-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-gray-400 text-sm">Draft Posts</p>
                        <p className="text-3xl font-bold">{stats.draftPosts}</p>
                      </div>
                      <FileText className="w-10 h-10 text-yellow-500" />
                    </div>
                  </div>
                </div>
              ) : (
                <div className="glass rounded-xl p-12 text-center text-gray-400">
                  No stats available
                </div>
              )}
            </div>
          )}

          {/* Users Tab */}
          {activeTab === 'users' && (
            <div className="glass rounded-xl overflow-hidden">
              {loading ? (
                <div className="flex justify-center items-center h-64">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
                </div>
              ) : (
                <table className="w-full">
                  <thead className="bg-white/5">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">
                        User
                      </th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">
                        Email
                      </th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">
                        Role
                      </th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">
                        Status
                      </th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">
                        Actions
                      </th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-white/10">
                    {users.map(user => (
                      <tr key={user.id} className="hover:bg-white/5">
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="flex items-center">
                            {user.avatarUrl ? (
                              <img
                                src={user.avatarUrl}
                                alt={user.username}
                                className="w-8 h-8 rounded-full mr-3"
                              />
                            ) : (
                              <div className="w-8 h-8 rounded-full bg-gradient-to-br from-purple-500 to-pink-500 flex items-center justify-center text-white text-sm font-semibold mr-3">
                                {user.username.charAt(0).toUpperCase()}
                              </div>
                            )}
                            <span className="font-medium">{user.username}</span>
                          </div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-gray-400">
                          {user.email}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <select
                            value={user.role}
                            onChange={(e) => handleRoleChange(user.id, e.target.value as any)}
                            className="input-field py-1 px-2"
                          >
                            <option value="STUDENT">Student</option>
                            <option value="TEACHER">Teacher</option>
                            <option value="ADMIN">Admin</option>
                          </select>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          {user.isBanned ? (
                            <span className="badge-red">Banned</span>
                          ) : (
                            <span className="badge-green">Active</span>
                          )}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <button
                            onClick={() => handleBanUser(user.id, user.isBanned)}
                            className={`btn-ghost flex items-center gap-1 ${
                              user.isBanned ? 'text-green-400' : 'text-red-400'
                            }`}
                          >
                            <Ban className="w-4 h-4" />
                            {user.isBanned ? 'Unban' : 'Ban'}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          )}

          {/* Categories Tab */}
          {activeTab === 'categories' && (
            <div className="space-y-6">
              {/* Create Category Form */}
              <div className="glass rounded-xl p-6">
                <h2 className="text-xl font-semibold mb-4">Create Category</h2>
                <form onSubmit={handleCreateCategory} className="flex gap-4">
                  <input
                    type="text"
                    value={newCategoryName}
                    onChange={(e) => setNewCategoryName(e.target.value)}
                    className="input-field flex-grow"
                    placeholder="Category name"
                  />
                  <button type="submit" className="btn-primary">
                    Create
                  </button>
                </form>
              </div>

              {/* Categories List */}
              <div className="glass rounded-xl">
                {loading ? (
                  <div className="flex justify-center items-center h-64">
                    <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
                  </div>
                ) : (
                  <div className="divide-y divide-white/10">
                    {categories.map(category => (
                      <div
                        key={category.id}
                        className="flex items-center justify-between px-6 py-4 hover:bg-white/5"
                      >
                        <span className="font-medium">{category.name}</span>
                        <button
                          onClick={() => handleDeleteCategory(category.id)}
                          className="btn-danger text-sm"
                        >
                          Delete
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      
    </ProtectedRoute>
  );
}
