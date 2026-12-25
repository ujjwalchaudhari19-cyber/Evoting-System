import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import Login from './pages/Login';
import Register from './pages/Register';
import FaceCheck from './pages/FaceCheck';
import VoterDashboard from './pages/VoterDashboard';
import VotePage from './pages/VotePage';
import VoterElectionDetail from './pages/VoterElectionDetail';
import ReceiptPage from './pages/ReceiptPage';
import AdminDashboard from './pages/AdminDashboard';
import AdminVoters from './pages/AdminVoters';
import AdminElections from './pages/AdminElections';
import AdminElectionDetail from './pages/AdminElectionDetail';
import AdminResults from './pages/AdminResults';
import AdminAudit from './pages/AdminAudit';
import PublicReceiptLookup from './pages/PublicReceiptLookup';
import Landing from './pages/Landing';
import Demo from './pages/Demo';
import { Terms, Privacy } from './pages/Legal';
import NotFound from './pages/NotFound';

function PrivateRoute({ children, requireAdmin, requireVoter, requireApproved, requireFaceCheck }) {
  const { isAuthenticated, isAdmin, isVoter, isApproved, faceCheckDone, loading } = useAuth();

  if (loading) return <main className="container page"><div className="skeleton" style={{ minHeight: 180 }} /></main>;

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (requireAdmin && !isAdmin) {
    return <Navigate to="/" replace />;
  }

  if (requireVoter && !isVoter) {
    return <Navigate to="/admin" replace />;
  }

  if (requireApproved && !isApproved) {
    return <Navigate to="/face-check" replace />;
  }

  if (requireFaceCheck && !faceCheckDone) {
    return <Navigate to="/face-check" replace />;
  }

  return children;
}

function HomeRoute() {
  const { isAuthenticated, isAdmin } = useAuth();
  if (!isAuthenticated) return <Landing />;
  if (isAdmin) return <Navigate to="/admin" replace />;
  return <PrivateRoute requireVoter requireFaceCheck><Layout /></PrivateRoute>;
}

function App() {
  return (
    <Routes>
      <Route path="/" element={<HomeRoute />}>
        <Route index element={<VoterDashboard />} />
      </Route>
      <Route path="/demo" element={<Demo />} />
      <Route path="/terms" element={<Terms />} />
      <Route path="/privacy" element={<Privacy />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/receipt" element={<PublicReceiptLookup />} />
      <Route path="/verify" element={<PublicReceiptLookup />} />

      <Route element={
        <PrivateRoute requireVoter requireFaceCheck>
          <Layout />
        </PrivateRoute>
      }>
        <Route path="/elections/:id" element={<VoterElectionDetail />} />
        <Route path="/vote/:id" element={<VotePage />} />
        <Route path="/receipt/:hash" element={<ReceiptPage />} />
      </Route>

      <Route path="/face-check" element={
        <PrivateRoute requireVoter>
          <FaceCheck />
        </PrivateRoute>
      } />

      <Route element={
        <PrivateRoute requireAdmin>
          <Layout />
        </PrivateRoute>
      }>
        <Route path="/admin" element={<AdminDashboard />} />
        <Route path="/admin/voters" element={<AdminVoters />} />
        <Route path="/admin/elections" element={<AdminElections />} />
        <Route path="/admin/elections/:id" element={<AdminElectionDetail />} />
        <Route path="/admin/results/:id" element={<AdminResults />} />
        <Route path="/admin/audit" element={<AdminAudit />} />
      </Route>

      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}

export default App;
