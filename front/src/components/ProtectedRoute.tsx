import type { ReactElement } from 'react';
import { Navigate } from 'react-router-dom';

interface Props {
  children: ReactElement;
  allowedRole: string;
}

export default function ProtectedRoute({
  children,
  allowedRole,
}: Props) {
  const role = localStorage.getItem('role');

  if (role !== allowedRole) {
    return <Navigate to="/login" replace />;
  }

  return children;
}