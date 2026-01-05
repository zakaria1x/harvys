import os

basedir = os.path.abspath(os.path.dirname(__file__))


class Config:
    """General configuration for the Flask app.

    Environment variables can override defaults:
    - SECRET_KEY
    - DATABASE_URL
    - JWT_SECRET_KEY
    """
    SECRET_KEY = os.environ.get("SECRET_KEY") or "dev-secret-key"
    SQLALCHEMY_DATABASE_URI = os.environ.get("DATABASE_URL") or (
        "sqlite:///" + os.path.join(basedir, "app.db")
    )
    SQLALCHEMY_TRACK_MODIFICATIONS = False
    JWT_SECRET_KEY = os.environ.get("JWT_SECRET_KEY") or SECRET_KEY
