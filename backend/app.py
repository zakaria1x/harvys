"""Main Flask application factory and entrypoint.

Run with:
  $ python app.py

Or use flask CLI after exporting `FLASK_APP=app.py`.
"""
from flask import Flask, jsonify
from config import Config
from extensions import db, migrate, cors

from blueprints.auth import auth_bp
from blueprints.suits import suits_bp
from blueprints.rentals import rentals_bp


def create_app(config_class=Config):
    app = Flask(__name__)
    app.config.from_object(config_class)

    # Initialize extensions
    db.init_app(app)
    migrate.init_app(app, db)
    cors.init_app(app)

    # Register blueprints
    app.register_blueprint(auth_bp)
    app.register_blueprint(suits_bp)
    app.register_blueprint(rentals_bp)

    @app.route("/health")
    def health():
        return jsonify({"success": True, "message": "OK"})

    return app


if __name__ == "__main__":
    app = create_app()
    # Create tables if they don't exist - helpful for quick start/dev
    with app.app_context():
        db.create_all()
    app.run(host="0.0.0.0", port=5000, debug=True)
