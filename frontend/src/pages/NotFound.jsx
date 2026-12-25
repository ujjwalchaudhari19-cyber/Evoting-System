import { Link } from 'react-router-dom';
import { Footer } from '../components/UI';
export default function NotFound() { return <div className="app-shell"><main className="container page"><div className="page-heading"><h1>Page not found</h1><p className="lede">The address does not point to a page in this project.</p></div><Link to="/">Return home</Link></main><Footer /></div>; }
