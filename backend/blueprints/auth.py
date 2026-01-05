"""Authentication blueprint: register and login endpoints.

This module provides:
- POST `/auth/register` : create a new user with hashed password
- POST `/auth/login`    : verify credentials and return a JWT token

It also exposes decorators `token_required` and `admin_required` used by other
blueprints to protect endpoints.
"""
from datetime import datetime, timedelta
from functools import wraps
import jwt
from flask import Blueprint, request, jsonify, current_app, g

from extensions import db
from models import User

auth_bp = Blueprint("auth", __name__, url_prefix="/auth")


def token_required(f):
    @wraps(f)
    def decorated(*args, **kwargs):
        auth_header = request.headers.get("Authorization", None)
        if not auth_header or not auth_header.startswith("Bearer "):
            return jsonify({"success": False, "message": "Missing token"}), 401
        token = auth_header.split(" ", 1)[1].strip()
        try:
            payload = jwt.decode(
                token, current_app.config["JWT_SECRET_KEY"], algorithms=["HS256"])
            user = User.query.get(payload.get("user_id"))
            if user is None:
                raise jwt.InvalidTokenError("User not found")
            g.current_user = user
        except jwt.ExpiredSignatureError:
            return jsonify({"success": False, "message": "Token expired"}), 401
        except Exception:
            return jsonify({"success": False, "message": "Invalid token"}), 401
        return f(*args, **kwargs)

    return decorated


def admin_required(f):
    @wraps(f)
    @token_required
    def decorated(*args, **kwargs):
        user = g.current_user
        if user.role != "admin":
            return jsonify({"success": False, "message": "Admin privilege required"}), 403
        return f(*args, **kwargs)

    return decorated


@auth_bp.route("/register", methods=["POST"])
def register():
    """Register a new user. Expected JSON: {username, password, role (optional)}"""
    data = request.get_json() or {}
    username = data.get("username", "").strip()
    password = data.get("password", "")
    role = data.get("role", "user")

    if not username or not password:
        return jsonify({"success": False, "message": "Username and password are required"}), 400

    if User.query.filter_by(username=username).first():
        return jsonify({"success": False, "message": "Username already exists"}), 400

    user = User(username=username, role=role)
    user.set_password(password)
    db.session.add(user)
    db.session.commit()

    return jsonify({"success": True, "message": "User created", "user": user.to_dict()}), 201


@auth_bp.route("/login", methods=["POST"])
def login():
    """Login and return a JWT token. Expected JSON: {username, password}"""
    data = request.get_json() or {}
    username = data.get("username", "").strip()
    password = data.get("password", "")

    if not username or not password:
        return jsonify({"success": False, "message": "Username and password are required"}), 400

    user = User.query.filter_by(username=username).first()
    if user is None or not user.check_password(password):
        return jsonify({"success": False, "message": "Invalid credentials"}), 401

    # Create a simple JWT token
    payload = {
        "user_id": user.id,
        "role": user.role,
        "exp": datetime.utcnow() + timedelta(days=1),
    }
    token = jwt.encode(
        payload, current_app.config["JWT_SECRET_KEY"], algorithm="HS256")

    return jsonify({"success": True, "token": token, "user": user.to_dict()})
