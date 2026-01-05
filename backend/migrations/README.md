This folder is a placeholder for Flask-Migrate/Alembic migration files.

To initialize migrations locally run:

Windows PowerShell:
```pwsh
python -m pip install -r requirements.txt
$env:FLASK_APP = "app.py"
flask db init
flask db migrate -m "Initial migration"
flask db upgrade
```

If you've already run `flask db init` this folder will be populated with
Alembic configuration and a `versions/` directory.
