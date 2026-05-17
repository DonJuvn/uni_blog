import { Link } from 'react-router-dom';
import type { Tag } from '../types';

interface TagBadgeProps {
  tag: Tag;
}

export default function TagBadge({ tag }: TagBadgeProps) {
  return (
    <Link
      to={`/search?tag=${tag.slug}`}
      className="badge-primary hover:bg-primary-500/30 transition-colors duration-200"
    >
      #{tag.name}
    </Link>
  );
}
