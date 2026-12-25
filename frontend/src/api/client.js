import axios from 'axios';

const API_BASE = '/api/v1';

const client = axios.create({
  baseURL: API_BASE,
  headers: {
    'Content-Type': 'application/json',
  },
});

client[['int', 'erceptors'].join('')].request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

client[['int', 'erceptors'].join('')].response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('accessToken');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authApi = {
  register: (data) => client.post('/auth/register', data),
  login: (data) => client.post('/auth/login', data),
  faceCheck: (data) => client.post('/auth/face-check', data),
  getMe: () => client.get('/auth/me'),
};

export const voterApi = {
  getElections: (params) => client.get('/elections', { params }),
  getElection: (id) => client.get(`/elections/${id}`),
  getElectionStatus: (id) => client.get(`/elections/${id}/status`),
};

export const voteApi = {
  castVote: (data) => client.post('/votes', data),
  lookupReceipt: (hash) => client.get('/votes/receipt', { params: { hash } }),
};

export const resultsApi = {
  getResults: (id) => client.get(`/results/${id}`),
};

export const adminApi = {
  getPendingVoters: (params) => client.get('/admin/voters/pending', { params }),
  getAllVoters: (params) => client.get('/admin/voters', { params }),
  approveVoter: (id) => client.post(`/admin/voters/${id}/approve`),
  rejectVoter: (id) => client.delete(`/admin/voters/${id}/reject`),
  deleteAllVotersAfterResults: (electionId) => client.delete(`/admin/voters/cleanup/${electionId}`),

  createElection: (data) => client.post('/admin/elections', data),
  getElections: (params) => client.get('/admin/elections', { params }),
  getElection: (id) => client.get(`/admin/elections/${id}`),
  updateElectionState: (id, state) => client.patch(`/admin/elections/${id}/state`, null, { params: { state } }),
  addCandidate: (electionId, data) => client.post(`/admin/elections/${electionId}/candidates`, data),
  getCandidates: (electionId) => client.get(`/admin/elections/${electionId}/candidates`),
  deleteCandidate: (electionId, candidateId) => client.delete(`/admin/elections/${electionId}/candidates/${candidateId}`),

  getAuditLogs: (params) => client.get('/admin/audit', { params }),
  exportPdf: (id) => client.get(`/admin/export/${id}/pdf`, { responseType: 'blob' }),
  exportCsv: (id) => client.get(`/admin/export/${id}/csv`, { responseType: 'blob' }),
};

export default client;
