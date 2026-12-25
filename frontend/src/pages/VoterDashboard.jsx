import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { voterApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { Alert, PageHeading, SkeletonTable, StateTag } from '../components/UI';

export default function VoterDashboard() {
  const { isApproved, refreshUser } = useAuth();
  const [elections, setElections] = useState([]);
  const [voterStatuses, setVoterStatuses] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;

    const loadElections = async () => {
      await refreshUser().catch(() => {});
      if (!active) return;

      try {
        const response = await voterApi.getElections({ page: 0, size: 50 });
        const loadedElections = response.data.content || response.data;
        setElections(loadedElections);
        const statusEntries = await Promise.all(loadedElections.map(async (election) => {
          const statusResponse = await voterApi.getElectionStatus(election.id);
          return [election.id, statusResponse.data.hasVoted];
        }));
        setVoterStatuses(Object.fromEntries(statusEntries));
      } catch (requestError) {
        setError(requestError.response?.data?.message || 'Elections could not be loaded.');
      } finally {
        setLoading(false);
      }
    };

    loadElections();
    const interval = window.setInterval(() => {
      refreshUser().catch(() => {});
    }, 10000);

    return () => {
      active = false;
      window.clearInterval(interval);
    };
  }, [refreshUser]);

  return (
    <>
      <PageHeading title="Your elections">
        Review election state and select an available ballot.
      </PageHeading>
      {!isApproved && (
        <Alert title="Notice">
          Your registration is waiting for administrator approval. You can review elections,
          but voting remains unavailable until approval.
        </Alert>
      )}
      {error && <Alert tone="error" title="Error">{error}</Alert>}
      <section className="panel">
        {loading ? <SkeletonTable /> : elections.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th scope="col">Election</th>
                  <th scope="col">State</th>
                  <th scope="col">Your status</th>
                  <th scope="col">Action</th>
                </tr>
              </thead>
              <tbody>
                {elections.map((item) => (
                  <tr key={item.id}>
                    <td>{item.title}</td>
                    <td><StateTag state={item.state} /></td>
                    <td>
                      {item.state !== 'LIVE'
                        ? `Voting ${item.state.toLowerCase()}`
                        : !isApproved ? 'Not eligible'
                          : voterStatuses[item.id] ? 'Voted' : 'Not voted'}
                    </td>
                    <td><Link to={`/elections/${item.id}`}>Open election</Link></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : <p className="empty">No elections are available.</p>}
      </section>
    </>
  );
}
