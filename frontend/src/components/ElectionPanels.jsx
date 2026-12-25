import { useState } from 'react';
import { Button, StateTag, Alert } from './UI';

export function BallotPanel({ election, candidates, onSubmit, submitting = false, error = '', demo = false }) {
  const [selected, setSelected] = useState('');
  const [reviewing, setReviewing] = useState(false);
  const live = election?.state === 'LIVE';
  const candidate = candidates.find((item) => String(item.id) === String(selected));
  if (!live) return <Alert title="Closed">Voting is available only while this election is LIVE.</Alert>;
  return <section className="panel"><div className="panel-heading"><div><div className="eyebrow">Ballot</div><h2>{election.title}</h2></div><StateTag state={election.state} /></div>{error && <Alert tone="error" title="Error">{error}</Alert>}
    {!reviewing ? <form onSubmit={(event) => { event.preventDefault(); if (selected) setReviewing(true); }} noValidate><fieldset className="form-stack"><legend className="field-label">Choose one candidate</legend>{candidates.map((item) => <label className="radio-row" key={item.id}><input type="radio" name="candidate" value={item.id} checked={String(selected) === String(item.id)} onChange={() => setSelected(item.id)} /><span>{item.name || item.candidateName}</span></label>)}</fieldset><div className="button-row" style={{ marginTop: 24 }}><Button type="submit" disabled={!selected}>Review ballot</Button></div></form> : <div><div className="ledger"><div>Election</div><div>{election.title}</div><div>Selection</div><div>{candidate?.name || candidate?.candidateName}</div></div><Alert title="Review">Confirming submits your one allowed ballot. Your selection cannot be changed after submission.</Alert><div className="button-row"><Button variant="outline" onClick={() => setReviewing(false)} disabled={submitting}>Change selection</Button><Button onClick={() => onSubmit(selected)} disabled={submitting}>{submitting ? 'Submitting ballot' : demo ? 'Record demo ballot' : 'Submit ballot'}</Button></div></div>}
  </section>;
}

export function ReceiptPanel({ receipt, electionTitle, onCopy }) {
  const [copied, setCopied] = useState(false);
  const copy = async () => { await onCopy?.(receipt.receiptHash); setCopied(true); };
  return <section className="panel"><div className="panel-heading"><div><div className="eyebrow">Receipt</div><h2>Ballot recorded</h2></div></div><p>Save this receipt code. It is shown after submitting a ballot and can be checked on the public verification page.</p><div className="ledger"><div>Election</div><div>{electionTitle}</div><div>Receipt hash</div><div className="receipt-field">{receipt.receiptHash}</div>{receipt.nonce && <><div>One-time nonce</div><div className="receipt-field">{receipt.nonce}</div></>}</div><div className="button-row" style={{ marginTop: 24 }}><Button variant="outline" onClick={copy}>Copy receipt</Button>{copied && <span role="status">Copied</span>}<Button to="/verify" variant="quiet">Open public verification</Button></div></section>;
}

export function ResultsPanel({ results, title = 'Results' }) {
  const candidates = results?.candidates || [];
  if (!results?.talliesVisible) return <section className="panel"><h2>{title}</h2><p>Candidate tallies are available after the election closes. Turnout is shown while voting is open.</p><div className="ledger"><div>Total ballots</div><div>{results?.totalVotes || 0}</div><div>Turnout</div><div>{Number(results?.turnoutPercentage || 0).toFixed(2)}%</div></div></section>;
  return <section className="panel"><h2>{title}</h2>{candidates.length ? <div className="table-wrap"><table><thead><tr><th scope="col">Rank</th><th scope="col">Candidate</th><th scope="col">Votes</th><th scope="col">Share</th></tr></thead><tbody>{candidates.map((candidate, index) => <tr key={candidate.candidateId || candidate.id}><td>{index + 1}</td><td>{candidate.candidateName || candidate.name}</td><td>{candidate.votes}</td><td>{Number(candidate.percentage || 0).toFixed(2)}%</td></tr>)}</tbody></table></div> : <p className="empty">No tally data is available.</p>}</section>;
}
