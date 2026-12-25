import { useState } from 'react';
import { BallotPanel, ReceiptPanel, ResultsPanel } from '../components/ElectionPanels';
import { Footer } from '../components/UI';
import { Link } from 'react-router-dom';

const election = { id: 'demo-election', title: 'Demo student council election', state: 'LIVE' };
const candidates = [{ id: 'a', name: 'Candidate one' }, { id: 'b', name: 'Candidate two' }];
const results = { talliesVisible: true, candidates: [{ id: 'a', name: 'Candidate one', votes: 18, percentage: 60 }, { id: 'b', name: 'Candidate two', votes: 12, percentage: 40 }] };
export default function Demo() { const [receipt, setReceipt] = useState(null); const submit = (candidateId) => setReceipt({ receiptHash: `demo-${candidateId}-receipt`, nonce: 'demo-nonce-not-recorded' }); return <div className="app-shell"><header className="site-header"><div className="container site-header__inner"><Link to="/" className="brand">College ballot</Link><Link to="/login">Sign in</Link></div></header><main className="container page"><div className="demo-banner" role="status">Demo election. Nothing is recorded.</div><div className="page-heading"><div className="eyebrow">Working product demo</div><h1>Cast a practice ballot, view a receipt, and read closed results.</h1></div><div className="two-column"><BallotPanel election={election} candidates={candidates} onSubmit={submit} demo />{receipt ? <ReceiptPanel receipt={receipt} electionTitle={election.title} onCopy={(value) => navigator.clipboard?.writeText(value)} /> : <ResultsPanel results={results} title="Demo results" />}</div></main><Footer /></div>; }
