# Gestion de Location de Costumes - Backend (Flask)

This is a simple Flask backend for an Android app called "Gestion de Location de Costumes".

Features:
- User registration and login (password hashing, roles: user/admin)
- Costume CRUD (id, name, category, size, price, image_url, available)
- Rental management (rent, return, list rentals)
- Blueprints, SQLAlchemy, Flask-Migrate, CORS support

Quick start (Windows PowerShell):

```pwsh
cd c:\Users\Hp\OneDrive\Desktop\androidProject\backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt

# optional: set secrets
$env:FLASK_APP = "app.py"
$env:JWT_SECRET_KEY = "a-strong-secret"

# initialize migrations and database
flask db init
flask db migrate -m "Initial migration"
flask db upgrade

# run app
python app.py
```

Endpoints summary:
- `POST /auth/register` {username, password, role?}
- `POST /auth/login` {username, password} -> returns JWT token
- `GET /costumes` list costumes
- `GET /costumes/<id>` get costume
- `POST /costumes` create (admin)
- `PUT /costumes/<id>` update (admin)
- `DELETE /costumes/<id>` delete (admin)
- `POST /rentals/rent` {costume_id} (authenticated)
- `POST /rentals/return/<rental_id>` (authenticated)
- `GET /rentals` list rentals (admin sees all, users see their own)

Notes:
- The project uses JWT tokens in the `Authorization: Bearer <token>` header.
- For quick development `python app.py` will create the SQLite DB file `app.db` if missing.
