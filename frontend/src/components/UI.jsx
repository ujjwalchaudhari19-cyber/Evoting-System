import { Link } from 'react-router-dom';

export function Button({ to, variant = 'solid', className = '', children, ...props }) {
  const classes = `btn ${variant === 'outline' ? 'btn--outline' : ''} ${variant === 'danger' ? 'btn--danger' : ''} ${variant === 'quiet' ? 'btn--quiet' : ''} ${className}`;
  return to ? <Link to={to} className={classes}>{children}</Link> : <button className={classes} {...props}>{children}</button>;
}

export function Alert({ tone = 'notice', title, children }) {
  return <div className={`alert alert--${tone}`} role={tone === 'error' ? 'alert' : 'status'} aria-live="polite"><strong>{title}</strong>{children && <div>{children}</div>}</div>;
}

export function StateTag({ state }) {
  return <span className={`state-tag state-tag--${String(state || '').toLowerCase()}`}>{state}</span>;
}

export function Field({ id, label, error, help, children }) {
  return <div className="field"><label className="field-label" htmlFor={id}>{label}</label>{children}{help && <p className="field-help">{help}</p>}<p className="field-error" id={`${id}-error`} aria-live="polite">{error}</p></div>;
}

export function SkeletonTable({ rows = 4 }) {
  return <div aria-label="Loading" aria-busy="true">{Array.from({ length: rows }, (_, index) => <div className="skeleton-row" key={index}><div className="skeleton" /><div className="skeleton" /><div className="skeleton" /></div>)}</div>;
}

export function PageHeading({ title, children, eyebrow }) {
  return <header className="page-heading">{eyebrow && <div className="eyebrow">{eyebrow}</div>}<h1>{title}</h1>{children && <p className="lede">{children}</p>}</header>;
}

export function Footer() {
  return <footer className="site-footer"><div className="container site-footer__inner"><span>College e-voting mini project</span><nav className="footer-links" aria-label="Footer"><Link to="/terms">Terms</Link><Link to="/privacy">Privacy</Link><Link to="/verify">Receipt check</Link></nav></div></footer>;
}
