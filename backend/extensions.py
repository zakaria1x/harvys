"""Initialize Flask extensions in one place for easy import.

This module creates extension objects but does not initialize them with
an app. Call `db.init_app(app)` etc. from `create_app` in `app.py`.
"""
from flask_sqlalchemy import SQLAlchemy
from flask_migrate import Migrate
from flask_cors import CORS

db = SQLAlchemy()
migrate = Migrate()
cors = CORS()
