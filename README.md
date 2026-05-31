# Encender Family Tree

> A web application for managing family relationships and genealogy, designed for family organizers aged 35–70 who need a single source of truth for multi-generational family structure.

## Quick Start

### Prerequisites
- Python 3.9+
- Node.js 18+
- Docker
- Git

### Backend
```bash
cd backend
cp .env.example .env
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
pip install -r requirements.txt
python manage.py migrate
python manage.py runserver
# API: http://localhost:8000
```

### Frontend
```bash
cd frontend
npm install
npm run dev
# App: http://localhost:5173
```

### Local Database
```bash
docker run -d --name postgres \
  -e POSTGRES_DB=family_tree \
  -e POSTGRES_USER=dev \
  -e POSTGRES_PASSWORD=dev \
  -p 5432:5432 postgres:15
```

## Environment Variables

### Backend (.env)
| Variable | Description | Example | Required |
|----------|-------------|---------|----------|
| DATABASE_URL | PostgreSQL JDBC connection string | postgresql://dev:dev@localhost:5432/family_tree | Yes |
| SECRET_KEY | Django secret key for session management | your-secret-key-here | Yes |
| DEBUG | Enable debug mode (dev only) | False | Yes |
| ALLOWED_HOSTS | Comma-separated list of allowed hosts | localhost,127.0.0.1 | Yes |
| EMAIL_BACKEND | Email configuration for password reset | django.core.mail.backends.console.EmailBackend | No |

### Frontend (.env.local)
| Variable | Description | Example | Required |
|----------|-------------|---------|----------|
| VITE_API_BASE_URL | Backend API base URL | http://localhost:8000/api | Yes |

## Running Tests

```bash
# Backend unit and integration tests
cd backend
python manage.py test

# Frontend component and integration tests
cd frontend
npm test

# Run all tests
cd .. && npm run test:all
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | /api/auth/register | Register new user account |
| POST | /api/auth/login | Authenticate user and return token |
| POST | /api/auth/logout | Invalidate user session |
| GET | /api/persons | List all family members |
| POST | /api/persons | Create new family member |
| GET | /api/persons/{id} | Retrieve family member details |
| PATCH | /api/persons/{id} | Update family member profile |
| DELETE | /api/persons/{id} | Remove family member |
| POST | /api/relationships | Define parent–child, spouse, or sibling relationship |
| DELETE | /api/relationships/{id} | Remove relationship |
| GET | /api/tree | Render family tree hierarchy (all generations) |
| GET | /api/tree?root={person_id} | Render family tree from specified member |
| GET | /api/persons/search?name={query} | Search persons by name |
| GET | /api/persons/filter?type={relationship} | Filter by relationship type (e.g., "grandparent") |

## Project Structure

```
encender-family-tree/
├── backend/                  # Django REST API
│   ├── manage.py
│   ├── requirements.txt
│   ├── .env.example
│   └── family_tree/          # Main app
│       ├── models.py         # Person, Relationship
│       ├── views.py          # API views
│       ├── serializers.py    # DRF serializers
│       └── urls.py           # Route configuration
├── frontend/                 # Vite + React
│   ├── package.json
│   ├── .env.example
│   ├── src/
│   │   ├── components/       # React components
│   │   ├── pages/            # Page layouts
│   │   └── api.js            # Axios client
│   └── vite.config.js
└── README.md
```

## Key Notes

- **Authentication**: Email/password login only; no OAuth or multi-user sharing in v1.
- **Data storage**: Single family tree per user account.
- **Performance**: Sub-1-second p99 API latency guaranteed for < 1000 records; no pagination or caching required.
- **Deployment**: AWS RDS PostgreSQL in us-east-1; separate dev and prod environments.
- **Privacy**: User controls family data access; standard data protection practices applied.