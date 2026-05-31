```tsx
// === FILE: frontend/src/types/index.ts ===

export interface Person {
  id: string;
  name: string;
  dateOfBirth: string;
  email: string;
  phone: string;
  relationshipTypeLabel: string;
  createdAt: string;
  updatedAt: string;
}

export interface PersonCreateInput {
  name: string;
  dateOfBirth: string;
  email: string;
  phone: string;
  relationshipTypeLabel: string;
}

export interface Relationship {
  id: string;
  personAId: string;
  personBId: string;
  type: 'parent-child' | 'spouse' | 'sibling';
  createdAt: string;
}

export interface RelationshipCreateInput {
  personAId: string;
  personBId: string;
  type: 'parent-child' | 'spouse' | 'sibling';
}

export interface TreeNode {
  person: Person;
  children: TreeNode[];
  spouses: Person[];
  siblings: Person[];
}

export interface ApiError {
  message: string;
}
```

```tsx
// === FILE: frontend/src/api/client.ts ===

import axios, { AxiosInstance, AxiosResponse } from 'axios';
import {
  Person,
  PersonCreateInput,
  Relationship,
  RelationshipCreateInput,
  TreeNode,
} from '../types';

const BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

function getApiKey(): string {
  return localStorage.getItem('apiKey') || '';
}

const http: AxiosInstance = axios.create({
  baseURL: BASE_URL,
});

http.interceptors.request.use((config) => {
  const key = getApiKey();
  if (key) {
    config.headers['X-API-Key'] = key;
  }
  return config;
});

// Person endpoints
export async function fetchPersons(): Promise<Person[]> {
  const res: AxiosResponse<Person[]> = await http.get('/persons');
  return res.data;
}

export async function searchPersons(query: string): Promise<Person[]> {
  const res: AxiosResponse<Person[]> = await http.get('/persons', {
    params: { search: query },
  });
  return res.data;
}

export async function filterPersonsByRelationshipType(
  type: string
): Promise<Person[]> {
  const res: AxiosResponse<Person[]> = await http.get('/persons', {
    params: { relationshipTypeLabel: type },
  });
  return res.data;
}

export async function createPerson(data: PersonCreateInput): Promise<Person> {
  const res: AxiosResponse<Person> = await http.post('/persons', data);
  return res.data;
}

export async function updatePerson(
  id: string,
  data: Partial<PersonCreateInput>
): Promise<Person> {
  const res: AxiosResponse<Person> = await http.put(`/persons/${id}`, data);
  return res.data;
}

export async function deletePerson(id: string): Promise<void> {
  await http.delete(`/persons/${id}`);
}

// Relationship endpoints
export async function fetchRelationships(): Promise<Relationship[]> {
  const res: AxiosResponse<Relationship[]> = await http.get('/relationships');
  return res.data;
}

export async function createRelationship(
  data: RelationshipCreateInput
): Promise<Relationship> {
  const res: AxiosResponse<Relationship> = await http.post(
    '/relationships',
    data
  );
  return res.data;
}

export async function deleteRelationship(id: string): Promise<void> {
  await http.delete(`/relationships/${id}`);
}

// Tree endpoint
export async function fetchTree(rootPersonId: string): Promise<TreeNode> {
  const res: AxiosResponse<TreeNode> = await http.get('/tree', {
    params: { rootPersonId },
  });
  return res.data;
}
```

```tsx
// === FILE: frontend/src/App.tsx ===

import React, { useState } from 'react';
import {
  BrowserRouter as Router,
  Routes,
  Route,
  NavLink,
  Navigate,
} from 'react-router-dom';
import MembersPage from './pages/MembersPage';
import RelationshipsPage from './pages/RelationshipsPage';
import TreePage from './pages/TreePage';
import LoginPage from './pages/LoginPage';
import './App.css';

function App() {
  const [apiKey, setApiKey] = useState<string>(
    () => localStorage.getItem('apiKey') || ''
  );

  function handleLogin(key: string) {
    localStorage.setItem('apiKey', key);
    setApiKey(key);
  }

  function handleLogout() {
    localStorage.removeItem('apiKey');
    setApiKey('');
  }

  if (!apiKey) {
    return (
      <Router>
        <Routes>
          <Route path="*" element={<LoginPage onLogin={handleLogin} />} />
        </Routes>
      </Router>
    );
  }

  return (
    <Router>
      <div className="app-container">
        <nav className="app-nav">
          <span className="app-nav-title">🌳 Encender Family Tree</span>
          <div className="app-nav-links">
            <NavLink
              to="/members"
              className={({ isActive }) =>
                isActive ? 'nav-link nav-link-active' : 'nav-link'
              }
            >
              Members
            </NavLink>
            <NavLink
              to="/relationships"
              className={({ isActive }) =>
                isActive ? 'nav-link nav-link-active' : 'nav-link'
              }
            >
              Relationships
            </NavLink>
            <NavLink
              to="/tree"
              className={({ isActive }) =>
                isActive ? 'nav-link nav-link-active' : 'nav-link'
              }
            >
              Tree View
            </NavLink>
            <button className="logout-btn" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </nav>
        <main className="app-main">
          <Routes>
            <Route path="/" element={<Navigate to="/members" replace />} />
            <Route path="/members" element={<MembersPage />} />
            <Route path="/relationships" element={<RelationshipsPage />} />
            <Route path="/tree" element={<TreePage />} />
            <Route path="*" element={<Navigate to="/members" replace />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
```

```css
/* === FILE: frontend/src/App.css === */

* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #f5f7fa;
  color: #2d3748;
}

.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-nav {
  background-color: #2b6cb0;
  color: #fff;
  padding: 0 24px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.15);
}

.app-nav-title {
  font-size: 1.1rem;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.app-nav-links {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-link {
  color: #bee3f8;
  text-decoration: none;
  padding: 6px 14px;
  border-radius: 4px;
  font-size: 0.9rem;
  transition: background-color 0.15s;
}

.nav-link:hover {
  background-color: rgba(255, 255, 255, 0.15);
  color: #fff;
}

.nav-link-active {
  background-color: rgba(255, 255, 255, 0.25);
  color: #fff;
  font-weight: 600;
}

.logout-btn {
  background: transparent;
  border: 1px solid #bee3f8;
  color: #bee3f8;
  padding: 6px 14px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.15s;
}

.logout-btn:hover {
  background-color: rgba(255, 255, 255, 0.15);
  color: #fff;
}

.app-main {
  flex: 1;
  padding: 24px;
  max-width: 1100px;
  width: 100%;
  margin: 0 auto;
}

/* Shared page styles */
.page-title {
  font-size: 1.5rem;
  font-weight: 700;
  margin-bottom: 20px;
  color: #1a365d;
}

.card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}

.card-title {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 14px;
  color: #2d3748;
}

.form-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 14px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  min-width: 160px;
}

.form-group label {
  font-size: 0.82rem;
  font-weight: 500;
  color: #4a5568;
}

.form-group input,
.form-group select {
  padding: 7px 10px;
  border: 1px solid #cbd5e0;
  border-radius: 4px;
  font-size: 0.9rem;
  background: #fff;
  color: #2d3748;
}

.form-group input:focus,
.form-group select:focus {
  outline: 2px solid #3182ce;
  outline-offset: 0;
  border-color: #3182ce;
}

.btn-primary {
  background-color: #3182ce;
  color: #fff;
  border: none;
  padding: 8px 18px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: background-color 0.15s;
}

.btn-primary:hover {
  background-color: #2b6cb0;
}

.btn-primary:disabled {
  background-color: #90cdf4;
  cursor: not-allowed;
}

.btn-danger {
  background-color: #e53e3e;
  color: #fff;
  border: none;
  padding: 5px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.82rem;
  transition: background-color 0.15s;
}

.btn-danger:hover {
  background-color: #c53030;
}

.btn-secondary {
  background-color: #edf2f7;
  color: #2d3748;
  border: 1px solid #cbd5e0;
  padding: 5px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.82rem;
  transition: background-color 0.15s;
}

.btn-secondary:hover {
  background-color: #e2e8f0;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.table th {
  text-align: left;
  padding: 8px 10px;
  background-color: #ebf4ff;
  color: #2b6cb0;
  font-weight: 600;
  border-bottom: 2px solid #bee3f8;
}

.table td {
  padding: 8px 10px;
  border-bottom: 1px solid #e2e8f0;
  vertical-align: middle;
}

.table tr:last-child td {
  border-bottom: none;
}

.table tr:hover td {
  background-color: #f7fafc;
}

.empty-state {
  color: #718096;
  font-size: 0.9rem;
  text-align: center;
  padding: 20px 0;
}

.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.search-bar input,
.search-bar select {
  padding: 7px 10px;
  border: 1px solid #cbd5e0;
  border-radius: 4px;
  font-size: 0.9rem;
  min-width: 200px;
}

.search-bar input:focus,
.search-bar select:focus {
  outline: 2px solid #3182ce;
  border-color: #3182ce;
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 0.78rem;
  font-weight: 500;
  background-color: #ebf4ff;
  color: #2b6cb0;
}

.inline-edit-row {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.inline-edit-row input,
.inline-edit-row select {
  padding: 4px 8px;
  border: 1px solid #cbd5e0;
  border-radius: 4px;
  font-size: 0.85rem;
  min-width: 100px;
}
```

```tsx
// === FILE: frontend/src/pages/LoginPage.tsx ===

import React, { useState } from 'react';

interface LoginPageProps {
  onLogin: (apiKey: string) => void;
}

function LoginPage({ onLogin }: LoginPageProps) {
  const [apiKey, setApiKey] = useState<string>('');
  const [error, setError] = useState<string>('');

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    const trimmed = apiKey.trim();
    if (!trimmed) {
      setError('API key is required.');
      return;
    }
    setError('');
    onLogin(trimmed);
  }

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: '#f5f7fa' }}>
      <div className="card" style={{ width: '100%', maxWidth: '380px' }}>
        <div style={{ textAlign: 'center', marginBottom: '20px' }}>
          <div style={{ fontSize: '2.4rem' }}>🌳</div>
          <h1 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#1a365d', marginTop: '8px' }}>
            Encender Family Tree
          </h1>
          <p style={{ color: '#718096', fontSize: '0.88rem', marginTop: '4px' }}>
            Enter your API key to continue
          </p>
        </div>
        <form onSubmit={handleSubmit}>
          <div className="form-group" style={{ marginBottom: '16px' }}>
            <label htmlFor="apiKey">API Key</label>
            <input
              id="apiKey"
              type="password"
              value={apiKey}
              onChange={(e) => setApiKey(e.target.value)}
              placeholder="Paste your API key here"
              autoFocus
            />
          </div>
          {error && <p style={{ color: 'red', fontSize: '0.85rem', marginBottom: '12px' }}>{error}</p>}
          <button className="btn-primary" type="submit" style={{ width: '100%' }}>
            Sign In
          </button>
        </form>
      </div>
    </div>
  );
}

export default LoginPage;
```

```tsx
// === FILE: frontend/src/pages/MembersPage.tsx ===

import React, { useState, useEffect, useCallback } from 'react';
import {
  fetchPersons,
  searchPersons,
  filterPersonsByRelationshipType,
  createPerson,
  updatePerson,
  deletePerson,
} from '../api/client';
import { Person, PersonCreateInput } from '../types';

const RELATIONSHIP_LABELS = [
  'grandparent',
  'parent',
  'child',
  'grandchild',
  'sibling',
  'spouse',
  'aunt/uncle',
  'niece/nephew',
  'cousin',
  'other',
];

const EMPTY_FORM: PersonCreateInput = {
  name: '',
  dateOfBirth: '',
  email: '',
  phone: '',
  relationshipTypeLabel: 'other',
};

function MembersPage() {
  const [persons, setPersons] = useState<Person[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string>('');
  const [formData, setFormData] = useState<PersonCreateInput>({ ...EMPTY_FORM });
  const [formError, setFormError] = useState<string>('');
  const [formSubmitting, setFormSubmitting] = useState<boolean>(false);
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [filterLabel, setFilterLabel] = useState<string>('');
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editData, setEditData] = useState<PersonCreateInput>({ ...EMPTY_FORM });

  const loadPersons = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      let data: Person[];
      if (searchQuery.trim()) {
        data = await searchPersons(searchQuery.trim());
      } else if (filterLabel) {
        data = await filterPersonsByRelationshipType(filterLabel);
      } else {
        data = await fetchPersons();
      }
      setPersons(data);
    } catch (err: unknown) {
      setError('Failed to load members. Please check your connection and API key.');
    } finally {
      setLoading(false);
    }
  }, [searchQuery, filterLabel]);

  useEffect(() => {
    const timer = setTimeout(() => {
      loadPersons();
    }, 300);
    return () => clearTimeout(timer);
  }, [loadPersons]);

  function handleFormChange(
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) {
    setFormData((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  }

  async function handleFormSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!formData.name.trim()) {
      setFormError('Name is required.');
      return;
    }
    setFormError('');
    setFormSubmitting(true);
    try {
      await createPerson(formData);
      setFormData({ ...EMPTY_FORM });
      await loadPersons();
    } catch (err: unknown) {
      setFormError('Failed to create member. Please try again.');
    } finally {
      setFormSubmitting(false);
    }
  }

  async function handleDelete(id: string) {
    if (!window.confirm('Delete this member and all their relationships?')) return;
    try {
      await deletePerson(id);
      setPersons((prev) => prev.filter((p) => p.id !== id));
    } catch (err: unknown) {
      setError('Failed to delete member.');
    }
  }

  function startEdit(person: Person) {
    setEditingId(person.id);
    setEditData({
      name: person.name,
      dateOfBirth: person.dateOfBirth,
      email: person.email,
      phone: person.phone,
      relationshipTypeLabel: person.relationshipTypeLabel,
    });
  }

  function cancelEdit() {
    setEditingId(null);
    setEditData({ ...EMPTY_FORM });
  }

  async function saveEdit(id: string) {
    if (!editData.name.trim()) return;
    try {
      const updated = await updatePerson(id, editData);
      setPersons((prev) => prev.map((p) => (p.id === id ? updated : p)));
      setEditingId(null);
    } catch (err: unknown) {
      setError('Failed to update member.');
    }
  }

  function handleEditChange(
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) {
    setEditData((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  }

  return (
    <div>
      <h1 className="page-title">Family Members</h1>

      {/* Create Form */}
      <div className="card">
        <h2 className="card-title">Add New Member</h2>
        <form onSubmit={handleFormSubmit}>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="name">Full Name *</label>
              <input
                id="name"
                name="name"
                value={formData.name}
                onChange={handleFormChange}
                placeholder="e.g. Jane Smith"
              />
            </div>
            <div className="form-group">
              <label htmlFor="dateOfBirth">Date of Birth</label>
              <input
                id="dateOfBirth"
                name="dateOfBirth"
                type="date"
                value={formData.dateOfBirth}
                onChange={handleFormChange}
              />
            </div>
            <div className="form-group">
              <label htmlFor="email">Email</label>
              <input
                id="email"
                name="email"
                type="email"
                value={formData.email}
                onChange={handleFormChange}
                placeholder="jane@example.com"
              />
            </div>
            <div className="form-group">
              <label htmlFor="phone">Phone</label>
              <input
                id="phone"
                name="phone"
                value={formData.phone}
                onChange={handleFormChange}
                placeholder="+1 555 000 0000"
              />
            </div>
            <div className="form-group">
              <label htmlFor="relationshipTypeLabel">Relationship Role</label>
              <select
                id="relationshipTypeLabel"
                name="relationshipTypeLabel"
                value={formData.relationshipTypeLabel}
                onChange={handleFormChange}
              >
                {RELATIONSHIP_LABELS.map((label) => (
                  <option key={label} value={label}>
                    {label.charAt(0).toUpperCase() + label.slice(1)}
                  </option>
                ))}
              </select>
            </div>
          </div>
          {formError && <p style={{ color: 'red', marginBottom: '10px', fontSize: '0.85rem' }}>{formError}</p>}
          <button className="btn-primary" type="submit" disabled={formSubmitting}>
            {formSubmitting ? 'Adding...' : 'Add Member'}
          </button>
        </form>
      </div>

      {/* Search & Filter */}
      <div className="card">
        <div className="search-bar">
          <input
            type="text"
            placeholder="Search by name..."
            value={searchQuery}
            onChange={(e) => {
              setSearchQuery(e.target.value);
              setFilterLabel('');
            }}
          />
          <select
            value={filterLabel}
            onChange={(e) => {
              setFilterLabel(e.target.value);
              setSearchQuery('');
            }}
          >
            <option value="">All relationship roles</option>
            {RELATIONSHIP_LABELS.map((label) => (
              <option key={label} value={label}>
                {label.charAt(0).toUpperCase() + label.slice(1)}
              </option>
            ))}
          </select>
          {(searchQuery || filterLabel) && (
            <button
              className="btn-secondary"
              onClick={() => {
                setSearchQuery('');
                setFilterLabel('');
              }}
            >
              Clear
            </button>
          )}
        </div>

        {error && <p style={{ color: 'red' }}>{error}</p>}
        {loading ? (
          <p>Loading...</p>
        ) : persons.length === 0 ? (
          <p className="empty-state">No members found.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Date of Birth</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Role</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {persons.map((person) =>
                editingId === person.id ? (
                  <tr key={person.id}>
                    <td>
                      <input
                        name="name"
                        value={editData.name}
                        onChange={handleEditChange}
                        style={{ width: '120px', padding: '4px 6px', border: '1px solid #cbd5e0', borderRadius: '4px' }}
                      />
                    </td>
                    <td>
                      <input
                        name="dateOfBirth"
                        type="date"
                        value={editData.dateOfBirth}
                        onChange={handleEditChange}
                        style={{ padding: '4px 6px', border: '1px solid #cbd5e0', borderRadius: '4px' }}
                      />
                    </td>
                    <td>
                      <input
                        name="email"
                        type="email"
                        value={editData.email}
                        onChange={handleEditChange}
                        style={{ width: '140px', padding: '4px 6px', border: '1px solid #cbd5e0', borderRadius: '4px' }}
                      />
                    </td>
                    <td>
                      <input
                        name="phone"
                        value={editData.phone}
                        onChange={handleEditChange}
                        style={{ width: '120px', padding: '4px 6px', border: '1px solid #cbd5e0', borderRadius: '4px' }}
                      />
                    </td>
                    <td>
                      <select
                        name="relationshipTypeLabel"
                        value={editData.relationshipTypeLabel}
                        onChange={handleEditChange}
                        style={{ padding: '4px 6px', border: '1px solid #cbd5e0', borderRadius: '4px' }}
                      >
                        {RELATIONSHIP_LABELS.map((label) => (
                          <option key={label} value={label}>
                            {label.charAt(0).toUpperCase() + label.slice(1)}
                          </option>
                        ))}
                      </select>
                    </td>
                    <td>
                      <div className="inline-edit-row">
                        <button
                          className="btn-primary"
                          onClick={() => saveEdit(person.id)}
                        >
                          Save
                        </button>
                        <button className="btn-secondary" onClick={cancelEdit}>
                          Cancel
                        </button>
                      </div>
                    </td>
                  </tr>
                ) : (
                  <tr key={person.id}>
                    <td>{person.name}</td>
                    <td>{person.dateOfBirth || '—'}</td>
                    <td>{person.email || '—'}</td>
                    <td>{person.phone || '—'}</td>
                    <td>
                      <span className="badge">{person.relationshipTypeLabel}</span>
                    </td>
                    <td>
                      <div className="inline-edit-row">
                        <button
                          className="btn-secondary"
                          onClick={() => startEdit(person)}
                        >
                          Edit
                        </button>
                        <button
                          className="btn-danger"
                          onClick={() => handleDelete(person.id)}
                        >
                          Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                )
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

export default MembersPage;
```

```tsx
// === FILE: frontend/src/pages/RelationshipsPage.tsx ===

import React, { useState, useEffect, useCallback } from 'react';
import {
  fetchPersons,
  fetchRelationships,
  createRelationship,
  deleteRelationship,
} from '../api/client';
import { Person, Relationship, RelationshipCreateInput } from '../types';

const RELATIONSHIP_TYPES: Array<{ value: Relationship['type']; label: string }> = [
  { value: 'parent-child', label: 'Parent → Child' },
  { value: 'spouse', label: 'Spouse' },
  { value: 'sibling', label: 'Sibling' },
];

const EMPTY_FORM: RelationshipCreateInput = {
  personAId: '',
  personBId: '',
  type: 'parent-child',
};

function RelationshipsPage() {
  const [persons, setPersons] = useState<Person[]>([]);
  const [relationships, setRelationships] = useState<Relationship[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string>('');
  const [formData, setFormData] = useState<RelationshipCreateInput>({ ...EMPTY_FORM });
  const [formError, setFormError] = useState<string>('');
  const [formSubmitting, setFormSubmitting] = useState<boolean>(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [personsData, relData] = await Promise.all([
        fetchPersons(),
        fetchRelationships(),
      ]);
      setPersons(personsData);
      setRelationships(relData);
    } catch (err: unknown) {
      setError('Failed to load data. Please check your connection and API key.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  function getPersonName(id: string): string {
    const person = persons.find((p) => p.id === id);
    return person ? person.name : `Unknown (${id})`;
  }

  function getRelationshipTypeLabel(type: Relationship['type']): string {
    const found = RELATIONSHIP_TYPES.find((t) => t.value === type);
    return found ? found.label : type;
  }

  function handleFormChange(
    e: React.ChangeEvent<HTMLSelectElement>
  ) {
    setFormData((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  }

  async function handleFormSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!formData.personAId) {
      setFormError('Please select the first person.');
      return;
    }
    if (!formData.personBId) {
      setFormError('Please select the second person.');
      return;
    }
    if (formData.personAId === formData.personBId) {
      setFormError('A person cannot have a relationship with themselves.');
      return;
    }
    setFormError('');
    setFormSubmitting(true);
    try {
      const created = await createRelationship(formData);
      setRelationships((prev) => [...prev, created]);
      setFormData({ ...EMPTY_FORM });
    } catch (err: unknown) {
      const axiosErr = err as { response?: { data?: { message?: string } } };
      const msg =
        axiosErr?.response?.data?.message ||
        'Failed to create relationship. It may already exist.';
      setFormError(msg);
    } finally {
      setFormSubmitting(false);
    }
  }

  async function handleDelete(id: string) {
    if (!window.confirm('Remove this relationship?')) return;
    try {
      await deleteRelationship(id);
      setRelationships((prev) => prev.filter((r) => r.id !== id));
    } catch (err: unknown) {
      setError('Failed to delete relationship.');
    }
  }

  return (
    <div>
      <h1 className="page-title">Relationships</h1>

      {/* Create Form */}
      <div className="card">
        <h2 className="card-title">Add Relationship</h2>
        {persons.length < 2 ? (
          <p className="empty-state">You need at least two members to define a relationship. Add members first.</p>
        ) : (
          <form onSubmit={handleFormSubmit}>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="personAId">Person A</label>
                <select
                  id="personAId"
                  name="personAId"
                  value={formData.personAId}
                  onChange={handleFormChange}
                >
                  <option value="">Select person...</option>
                  {persons.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="type">Relationship Type</label>
                <select
                  id="type"
                  name="type"
                  value={formData.type}
                  onChange={handleFormChange}
                >
                  {RELATIONSHIP_TYPES.map((t) => (
                    <option key={t.value} value={t.value}>
                      {t.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="personBId">Person B</label>
                <select
                  id="personBId"
                  name="personBId"
                  value={formData.personBId}
                  onChange={handleFormChange}
                >
                  <option value="">Select person...</option>
                  {persons
                    .filter((p) => p.id !== formData.personAId)
                    .map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.name}
                      </option>
                    ))}
                </select>
              </div>
            </div>
            {formError && <p style={{ color: 'red', marginBottom: '10px', fontSize: '0.85rem' }}>{formError}</p>}
            <button className="btn-primary" type="submit" disabled={formSubmitting}>
              {formSubmitting ? 'Adding...' : 'Add Relationship'}
            </button>
          </form>
        )}
      </div>

      {/* Relationships List */}
      <div className="card">
        <h2 className="card-title">All Relationships ({relationships.length})</h2>
        {error && <p style={{ color: 'red' }}>{error}</p>}
        {loading ? (
          <p>Loading...</p>
        ) : relationships.length === 0 ? (
          <p className="empty-state">No relationships defined yet.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Person A</th>
                <th>Relationship</th>
                <th>Person B</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {relationships.map((rel) => (
                <tr key={rel.id}>
                  <td>{getPersonName(rel.personAId)}</td>
                  <td>
                    <span className="badge">
                      {getRelationshipTypeLabel(rel.type)}
                    </span>
                  </td>
                  <td>{getPersonName(rel.personBId)}</td>
                  <td>
                    <button
                      className="btn-danger"
                      onClick={() => handleDelete(rel.id)}
                    >
                      Remove
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

export default RelationshipsPage;
```

```tsx
// === FILE: frontend/src/pages/TreePage.tsx ===

import React, { useState, useEffect, useCallback } from 'react';
import { fetchPersons, fetchTree } from '../api/client';
import { Person, TreeNode } from '../types';

interface TreeNodeProps {
  node: TreeNode;
  depth: number;
}

function TreeNodeView({ node, depth }: TreeNodeProps) {
  const [collapsed, setCollapsed] = useState<boolean>(false);
  const hasChildren = node.children && node.children.length > 0;
  const hasSpouses = node.spouses && node.spouses.length > 0;
  const hasSiblings = node.siblings && node.siblings.length > 0;

  return (
    <div style={{ marginLeft: depth === 0 ? 0 : 24, marginTop: 6 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
        {hasChildren && (
          <button
            onClick={() => setCollapsed((c) => !c)}
            style={{
              background: 'none',
              border: '1px solid #bee3f8',
              borderRadius: '3px',
              cursor: 'pointer',
              padding: '0 5px',
              fontSize: '0.78rem',
              color: '#2b6cb0',
              lineHeight: '1.4',
              minWidth: 20,
            }}
          >
            {collapsed ? '▶' : '▼'}
          </button>
        )}
        {!hasChildren && (
          <span style={{ display: 'inline-block', width: 20 }} />
        )}
        <div
          style={{
            background: depth === 0 ? '#2b6cb0' : '#ebf8ff',
            color: depth === 0 ? '#fff' : '#1a365d',
            border: `1px solid ${depth === 0 ? '#2b6cb0' : '#bee3f8'}`,
            borderRadius: '6px',
            padding: '5px 12px',
            fontSize: '0.88rem',
            fontWeight: depth === 0 ? 700 : 400,
          }}
        >
          <span>{node.person.name}</span>
          {node.person.dateOfBirth && (
            <span style={{ marginLeft: 8, fontSize: '0.78rem', opacity: 0.75 }}>
              b. {node.person.dateOfBirth}
            </span>
          )}
          <span
            style={{
              marginLeft: 8,
              fontSize: '0.75rem',
              background: depth === 0 ? 'rgba(255,255,255,0.2)' : '#bee3f8',
              color: depth === 0 ? '#fff' : '#2b6cb0',
              borderRadius: '10px',
              padding: '1px 7px',
            }}
          >
            {node.person.relationshipTypeLabel}
          </span>
        </div>

        {hasSpouses && (
          <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
            <span style={{ color: '#e53e3e', fontSize: '0.85rem', margin: '0 4px' }}>♥</span>
            {node.spouses.map((spouse) => (
              <div
                key={spouse.id}
                style={{
                  background: '#fff5f5',
                  border: '1px solid #fed7d7',
                  borderRadius: '6px',
                  padding: '5px 10px',
                  fontSize: '0.85rem',
                  color: '#742a2a',
                }}
              >
                {spouse.name}
                {spouse.dateOfBirth && (
                  <span style={{ marginLeft: 6, fontSize: '0.75rem', opacity: 0.7 }}>
                    b. {spouse.dateOfBirth}
                  </span>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      {hasSiblings && depth === 0 && (
        <div
          style={{
            marginLeft: 28,
            marginTop: 4,
            display: 'flex',
            flexWrap: 'wrap',
            gap: 6,
            alignItems: 'center',
          }}
        >
          <span style={{ fontSize: '0.78rem', color: '#718096' }}>Siblings:</span>
          {node.siblings.map((sib) => (
            <div
              key={sib.id}
              style={{
                background: '#f0fff4',
                border: '1px solid #c6f6d5',
                borderRadius: '6px',
                padding: '3px 9px',
                fontSize: '0.82rem',
                color: '#276749',
              }}
            >
              {sib.name}
            </div>
          ))}
        </div>
      )}

      {!collapsed && hasChildren && (
        <div
          style={{
            borderLeft: '2px solid #bee3f8',
            marginLeft: 32,
            paddingLeft: 4,
            marginTop: 4,
          }}
        >
          {node.children.map((child) => (
            <TreeNodeView key={child.person.id} node={child} depth={depth + 1} />
          ))}
        </div>
      )}
    </div>
  );
}

function TreePage() {
  const [persons, setPersons] = useState<Person[]>([]);
  const [rootId, setRootId] = useState<string>('');
  const [treeData, setTreeData] = useState<TreeNode | null>(null);
  const [personsLoading, setPersonsLoading] = useState<boolean>(true);
  const [treeLoading, setTreeLoading] = useState<boolean>(false);
  const [personsError, setPersonsError] = useState<string>('');
  const [treeError, setTreeError] = useState<string>('');

  useEffect(() => {
    async function loadPersons() {
      setPersonsLoading(true);
      setPersonsError('');
      try {
        const data = await fetchPersons();
        setPersons(data);
        if (data.length > 0) {
          setRootId(data[0].id);
        }
      } catch (err: unknown) {
        setPersonsError('Failed to load members.');
      } finally {
        setPersonsLoading(false);
      }
    }
    loadPersons();
  }, []);

  const loadTree = useCallback(async () => {
    if (!rootId) return;
    setTreeLoading(true);
    setTreeError('');
    setTreeData(null);
    try {
      const data = await fetchTree(rootId);
      setTreeData(data);
    } catch (err: unknown) {
      setTreeError('Failed to load family tree for the selected member.');
    } finally {
      setTreeLoading(false);
    }
  }, [rootId]);

  useEffect(() => {
    if (rootId) {
      loadTree();
    }
  }, [loadTree, rootId]);

  return (
    <div>
      <h1 className="page-title">Family Tree View</h1>

      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
          <label htmlFor="rootSelect" style={{ fontWeight: 600, fontSize: '0.9rem', color: '#2d3748' }}>
            View tree from:
          </label>
          {personsLoading ? (
            <p>Loading...</p>
          ) : personsError ? (
            <p style={{ color: 'red' }}>{personsError}</p>
          ) : persons.length === 0 ? (
            <p className="empty-state">No members available. Add members first.</p>
          ) : (
            <select
              id="rootSelect"
              value={rootId}
              onChange={(e) => setRootId(e.target.value)}
              style={{
                padding: '7px 12px',
                border: '1px solid #cbd5e0',
                borderRadius: '4px',
                fontSize: '0.9rem',
                minWidth: 200,
              }}
            >
              {persons.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.name}
                </option>
              ))}
            </select>
          )}
          {rootId && (
            <button className="btn-primary" onClick={loadTree} disabled={treeLoading}>
              {treeLoading ? 'Loading...' : 'Refresh'}
            </button>
          )}
        </div>
      </div>

      {rootId && (
        <div className="card">
          <h2 className="card-title" style={{ marginBottom: 16 }}>
            Tree rooted at:{' '}
            <span style={{ color: '#2b6cb0' }}>
              {persons.find((p) => p.id === rootId)?.name || ''}
            </span>
          </h2>

          <div
            style={{
              display: 'flex',
              gap: 16,
              marginBottom: 14,
              fontSize: '0.8rem',
              flexWrap: 'wrap',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 5 }}>
              <div style={{ width: 14, height: 14, background: '#2b6cb0', borderRadius: 3 }} />
              <span>Root / Selected</span>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 5 }}>
              <div style={{ width: 14, height: 14, background: '#ebf8ff', border: '1px solid #bee3f8', borderRadius: 3 }} />
              <span>Descendant</span>
            </div>
            