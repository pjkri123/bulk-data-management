import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/employees',
  headers: { 'Content-Type': 'application/json' }
});

export const employeeApi = {
  getAll: async () => (await api.get('')).data,
  createBulk: async (employees) => (await api.post('/bulk', employees)).data,
  updateBulk: async (employees) => (await api.put('/bulk', employees)).data,
  deleteOne: async (id) => api.delete(`/${id}`),
  deleteBulk: async (ids) => api.delete('/bulk', { data: ids }),
};

export function getApiError(error) {
  return error.response?.data?.message || error.response?.data?.error ||
    error.message || 'Something went wrong. Please try again.';
}