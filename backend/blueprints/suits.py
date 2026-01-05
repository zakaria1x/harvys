"""Suit management blueprint (CRUD).

Routes:
- GET `/suits` - list suits
- GET `/suits/<id>` - get a suit
- POST `/suits` - create (admin)
- PUT `/suits/<id>` - update (admin)
- DELETE `/suits/<id>` - delete (admin)
"""
from flask import Blueprint, request, jsonify, g

from extensions import db
from models import Suit
from blueprints.auth import token_required, admin_required

suits_bp = Blueprint("suits", __name__, url_prefix="/suits")


@suits_bp.route("", methods=["GET"])
def list_suits():
    """Return a list of suits. Supports optional ?available=true/false"""
    args = request.args
    q = Suit.query
    if "available" in args:
        val = args.get("available").lower()
        if val in ("true", "1"):
            q = q.filter_by(available=True)
        elif val in ("false", "0"):
            q = q.filter_by(available=False)
    suits = [s.to_dict() for s in q.all()]
    return jsonify({"success": True, "suits": suits})


@suits_bp.route("/<int:suit_id>", methods=["GET"])
def get_suit(suit_id):
    suit = Suit.query.get(suit_id)
    if not suit:
        return jsonify({"success": False, "message": "Suit not found"}), 404
    return jsonify({"success": True, "suit": suit.to_dict()})


@suits_bp.route("", methods=["POST"])
@admin_required
def create_suit():
    data = request.get_json() or {}
    name = data.get("name", "").strip()
    price = data.get("price", 0.0)

    if not name:
        return jsonify({"success": False, "message": "Name is required"}), 400

    suit = Suit(
        name=name,
        category=data.get("category"),
        size=data.get("size"),
        price=float(price),
        image_url=data.get("image_url"),
        available=bool(data.get("available", True)),
    )
    db.session.add(suit)
    db.session.commit()
    return jsonify({"success": True, "suit": suit.to_dict()}), 201


@suits_bp.route("/<int:suit_id>", methods=["PUT"])
@admin_required
def update_suit(suit_id):
    suit = Suit.query.get(suit_id)
    if not suit:
        return jsonify({"success": False, "message": "Suit not found"}), 404
    data = request.get_json() or {}
    for field in ("name", "category", "size", "image_url"):
        if field in data:
            setattr(suit, field, data.get(field))
    if "price" in data:
        try:
            suit.price = float(data.get("price"))
        except Exception:
            pass
    if "available" in data:
        suit.available = bool(data.get("available"))
    db.session.commit()
    return jsonify({"success": True, "suit": suit.to_dict()})


@suits_bp.route("/<int:suit_id>", methods=["DELETE"])
@admin_required
def delete_suit(suit_id):
    suit = Suit.query.get(suit_id)
    if not suit:
        return jsonify({"success": False, "message": "Suit not found"}), 404
    db.session.delete(suit)
    db.session.commit()
    return jsonify({"success": True, "message": "Deleted"})
