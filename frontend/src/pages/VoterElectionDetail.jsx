import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { voterApi } from '../api/client';
import { Alert, Button, PageHeading, SkeletonTable, StateTag } from '../components/UI';
export default function VoterElectionDetail() {
  const { id } = useParams();
  const [election, setElection] = useState(null);
  const [error, setError] = useState('');

  const loadElection = useCallback(async () => {
    setError('');
    try {
      const response = await voterApi.getElection(id);
      setElection(response.data);
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Election could not be loaded. Check that the backend is running and try again.');
    }
  }, [id]);

  useEffect(() => {
    loadElection();
  }, [loadElection]);

  if (error) {
    return (
      <section className="panel">
        <Alert tone="error" title="Election unavailable">{error}</Alert>
        <Button onClick={loadElection}>Retry</Button>
      </section>
    );
  }

  if (!election) return <SkeletonTable rows={3} />;

  return (
    <>
      <PageHeading title={election.title}>Election information and candidate list.</PageHeading>
      <section className="panel">
        <div className="panel-heading"><h2>Candidates</h2><StateTag state={election.state} /></div>
        {election.candidates?.length ? (
          <div className="table-wrap">
            <table>
              <thead><tr><th scope="col">Number</th><th scope="col">Candidate</th></tr></thead>
              <tbody>{election.candidates.map((candidate, index) => (
                <tr key={candidate.id}><td>{index + 1}</td><td>{candidate.name}</td></tr>
              ))}</tbody>
            </table>
          </div>
        ) : <p className="empty">No candidates have been added.</p>}
        <div className="button-row" style={{ marginTop: 24 }}>
          <Button to="/" variant="outline">Back to elections</Button>
          {election.state === 'LIVE' && <Button to={`/vote/${election.id}`}>Open ballot</Button>}
          {election.state === 'CLOSED' && <Button to={`/results/${election.id}`} variant="outline">View results</Button>}
        </div>
      </section>
    </>
  );
}
