import { leaveTo } from '../lib/navigation';
import { useAuth } from '../useAuth';

/** `useAuth().signOut` followed by a full page replace to `redirectTo` (default `/`, US1-4). Stays on the page when a guard said no. */
export function useSignOut(redirectTo = '/') {
  const { signOut } = useAuth();
  return async () => {
    if (await signOut()) leaveTo(redirectTo);
  };
}
