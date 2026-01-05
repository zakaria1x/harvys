"""Costume management blueprint (CRUD).

Routes:
- GET `/costumes` - list costumes
- GET `/costumes/<id>` - get a costume
- POST `/costumes` - create (admin)
- PUT `/costumes/<id>` - update (admin)
- DELETE `/costumes/<id>` - delete (admin)
"""
from flask import Blueprint, request, jsonify, g

from extensions import db
from models import Costume
from blueprints.auth import token_required, admin_required

costumes_bp = Blueprint("costumes", __name__, url_prefix="/costumes")


@costumes_bp.route("", methods=["GET"])
def list_costumes():
    """Return a list of costumes. Supports optional ?available=true/false"""
    args = request.args
    q = Costume.query
    if "available" in args:
        val = args.get("available").lower()
        if val in ("true", "1"):
            q = q.filter_by(available=True)
        elif val in ("false", "0"):
            q = q.filter_by(available=False)
    costumes = [c.to_dict() for c in q.all()]
    return jsonify({"success": True, "costumes": costumes})


@costumes_bp.route("/<int:costume_id>", methods=["GET"])
def get_costume(costume_id):
    c = Costume.query.get(costume_id)
    if not c:
        return jsonify({"success": False, "message": "Costume not found"}), 404
    return jsonify({"success": True, "costume": c.to_dict()})


@costumes_bp.route("", methods=["POST"])
@admin_required
def create_costume():
    data = request.get_json() or {}
    name = data.get("name", "").strip()
    price = data.get("price", 0.0)

    if not name:
        return jsonify({"success": False, "message": "Name is required"}), 400

    costume = Costume(
        name=name,
        category=data.get("category"),
        size=data.get("size"),
        price=float(price),
        image_url=data.get("image_url"),
        available=bool(data.get("available", True)),
    )
    db.session.add(costume)
    db.session.commit()
    return jsonify({"success": True, "costume": costume.to_dict()}), 201


@costumes_bp.route("/<int:costume_id>", methods=["PUT"])
@admin_required
def update_costume(costume_id):
    costume = Costume.query.get(costume_id)
    if not costume:
        return jsonify({"success": False, "message": "Costume not found"}), 404
    data = request.get_json() or {}
    for field in ("name", "category", "size", "image_url"):
        if field in data:
            setattr(costume, field, data.get(field))
    if "price" in data:
        try:
            costume.price = float(data.get("price"))
        except Exception:
            pass
    if "available" in data:
        costume.available = bool(data.get("available"))
    db.session.commit()
    return jsonify({"success": True, "costume": costume.to_dict()})


@costumes_bp.route("/<int:costume_id>", methods=["DELETE"])
@admin_required
def delete_costume(costume_id):
    costume = Costume.query.get(costume_id)
    if not costume:
        return jsonify({"success": False, "message": "Costume not found"}), 404
    db.session.delete(costume)
    db.session.commit()
    return jsonify({"success": True, "message": "Deleted"})
