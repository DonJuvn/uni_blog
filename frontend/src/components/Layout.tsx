import type { ReactNode } from 'react';
import Navbar from './Navbar';

export default function Layout({ children }: { children: ReactNode }) {
  return (
    <div className="min-h-screen bg-surface-950">
      <Navbar />
      <main className="min-h-screen">{children}</main>
    </div>
  );
}
