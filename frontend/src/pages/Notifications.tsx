import { useEffect, useState } from 'react';
import { notificationsApi } from '../api';
import { Notification } from '../types';
import ProtectedRoute from '../components/ProtectedRoute';
import { MessageCircle, Heart, UserPlus, Bell, Check } from 'lucide-react';
import toast from 'react-hot-toast';

export default function Notifications() {
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchNotifications = async () => {
      try {
        const response = await notificationsApi.getAll();
        setNotifications(response.data);
      } catch (error) {
        console.error('Failed to fetch notifications:', error);
        toast.error('Failed to load notifications');
      } finally {
        setLoading(false);
      }
    };

    fetchNotifications();
  }, []);

  const getNotificationIcon = (type: string) => {
    switch (type) {
      case 'COMMENT':
        return <MessageCircle className="w-5 h-5" />;
      case 'LIKE':
        return <Heart className="w-5 h-5" />;
      case 'FOLLOW':
        return <UserPlus className="w-5 h-5" />;
      case 'SYSTEM':
        return <Bell className="w-5 h-5" />;
      default:
        return <Bell className="w-5 h-5" />;
    }
  };

  const getNotificationColor = (type: string) => {
    switch (type) {
      case 'COMMENT':
        return 'text-blue-400';
      case 'LIKE':
        return 'text-red-400';
      case 'FOLLOW':
        return 'text-green-400';
      case 'SYSTEM':
        return 'text-purple-400';
      default:
        return 'text-gray-400';
    }
  };

  const handleMarkAsRead = async (id: string) => {
    try {
      await notificationsApi.markRead(id);
      setNotifications(notifications.map(n =>
        n.id === id ? { ...n, isRead: true } : n
      ));
    } catch (error) {
      console.error('Failed to mark as read:', error);
    }
  };

  const handleMarkAllAsRead = async () => {
    try {
      await notificationsApi.markAllRead();
      setNotifications(notifications.map(n => ({ ...n, isRead: true })));
      toast.success('All notifications marked as read');
    } catch (error) {
      console.error('Failed to mark all as read:', error);
      toast.error('Failed to mark all as read');
    }
  };

  return (
    <ProtectedRoute>
      
        <div className="page-container">
          <div className="flex items-center justify-between mb-6">
            <h1 className="text-3xl font-bold flex items-center gap-3">
              <Bell className="w-8 h-8 text-purple-500" />
              <span className="gradient-text">Notifications</span>
            </h1>

            {notifications.length > 0 && (
              <button
                onClick={handleMarkAllAsRead}
                className="btn-secondary flex items-center gap-2"
              >
                <Check className="w-4 h-4" />
                Mark all as read
              </button>
            )}
          </div>

          {loading ? (
            <div className="flex justify-center items-center h-64">
              <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
            </div>
          ) : notifications.length === 0 ? (
            <div className="glass rounded-xl p-12 text-center text-gray-400">
              <Bell className="w-16 h-16 mx-auto mb-4 opacity-50" />
              <h2 className="text-xl font-semibold mb-2">No notifications</h2>
              <p>You're all caught up!</p>
            </div>
          ) : (
            <div className="space-y-4">
              {notifications.map(notification => (
                <div
                  key={notification.id}
                  className={`glass rounded-xl p-4 transition-all ${
                    !notification.isRead ? 'border-l-4 border-purple-500' : ''
                  }`}
                >
                  <div className="flex items-start gap-4">
                    {/* Icon */}
                    <div className={`p-2 rounded-full bg-white/5 ${getNotificationColor(notification.type)}`}>
                      {getNotificationIcon(notification.type)}
                    </div>

                    {/* Content */}
                    <div className="flex-grow">
                      <p className={`text-gray-200 ${!notification.isRead ? 'font-semibold' : ''}`}>
                        {notification.payload || 'Notification'}
                      </p>
                      <p className="text-sm text-gray-500 mt-1">
                        {new Date(notification.createdAt).toLocaleString()}
                      </p>
                    </div>

                    {/* Mark as read button */}
                    {!notification.isRead && (
                      <button
                        onClick={() => handleMarkAsRead(notification.id)}
                        className="btn-ghost text-sm"
                      >
                        Mark as read
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      
    </ProtectedRoute>
  );
}
