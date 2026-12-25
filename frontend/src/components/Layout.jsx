import { Outlet, NavLink, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Footer } from './UI';

export default function Layout() {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate(isAdmin ? '/login' : '/');
  };

  return (
    <div className="app-shell">
      <a className="skip-link" href="#main-content">Skip to content</a>
      <header className="site-header">
        <div className="container site-header__inner">
          <Link to={isAdmin ? '/admin' : '/'} className="brand">College ballot</Link>
          <nav className="top-nav" aria-label="Primary navigation">
            {isAdmin ? (
              <>
                <NavLink to="/admin" className={({ isActive }) => isActive ? 'nav-current' : ''}>Overview</NavLink>
                <NavLink to="/admin/voters" className={({ isActive }) => isActive ? 'nav-current' : ''}>Voters</NavLink>
                <NavLink to="/admin/elections" className={({ isActive }) => isActive ? 'nav-current' : ''}>Elections</NavLink>
                <NavLink to="/admin/audit" className={({ isActive }) => isActive ? 'nav-current' : ''}>Audit log</NavLink>
              </>
            ) : (
              <>
                <NavLink to="/" className={({ isActive }) => isActive ? 'nav-current' : ''}>Elections</NavLink>
              </>
            )}
            <span className="eyebrow">{user?.name}: {user?.role === 'ROLE_ADMIN' ? 'Admin' : 'Voter'}</span>
            <button onClick={handleLogout} className="btn btn--outline btn--small">Sign out</button>
          </nav>
        </div>
      </header>
      <main className="container page" id="main-content"><Outlet /></main>
      <Footer />
    </div>
  );
}
