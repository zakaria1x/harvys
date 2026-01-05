"""Rental management blueprint: rent, return, list rentals."""
from datetime import datetime
from flask import Blueprint, request, jsonify, g

from extensions import db
from models import Rental, Suit
from blueprints.auth import token_required, admin_required

rentals_bp = Blueprint("rentals", __name__, url_prefix="/rentals")


@rentals_bp.route("/rent", methods=["POST"])
@token_required
def rent_suit():
    """Rent a suit. Expected JSON: {suit_id} Uses authenticated user."""
    data = request.get_json() or {}
    suit_id = data.get("suit_id")
    if not suit_id:
        return jsonify({"success": False, "message": "suit_id is required"}), 400

    suit = Suit.query.get(suit_id)
    if not suit:
        return jsonify({"success": False, "message": "Suit not found"}), 404
    if not suit.available:
        return jsonify({"success": False, "message": "Suit not available"}), 400

    rental = Rental(user_id=g.current_user.id,
                    suit_id=suit.id, status="rented")
    suit.available = False
    db.session.add(rental)
    db.session.commit()
    return jsonify({"success": True, "rental": rental.to_dict()}), 201


@rentals_bp.route("/return/<int:rental_id>", methods=["POST"])
@token_required
def return_suit(rental_id):
    """Return a previously rented suit. Admins can return any; users only their own."""
    rental = Rental.query.get(rental_id)
    if not rental:
        return jsonify({"success": False, "message": "Rental not found"}), 404

    # Allow user who rented or admin to return
    if g.current_user.id != rental.user_id and g.current_user.role != "admin":
        return jsonify({"success": False, "message": "Not authorized to return"}), 403

    if rental.status == "returned":
        return jsonify({"success": False, "message": "Already returned"}), 400

    rental.return_date = datetime.utcnow()
    rental.status = "returned"
    # mark suit available
    suit = Suit.query.get(rental.suit_id)
    if suit:
        suit.available = True

    db.session.commit()
    return jsonify({"success": True, "rental": rental.to_dict()})


@rentals_bp.route("", methods=["GET"])
@token_required
def list_rentals():
    """List rentals. Admin sees all; user sees own rentals."""
    if g.current_user.role == "admin":
        rentals = Rental.query.all()
    else:
        rentals = Rental.query.filter_by(user_id=g.current_user.id).all()
    return jsonify({"success": True, "rentals": [r.to_dict() for r in rentals]})


@rentals_bp.route("/<int:rental_id>", methods=["GET"])
@token_required
def get_rental(rental_id):
    rental = Rental.query.get(rental_id)
    if not rental:
        return jsonify({"success": False, "message": "Rental not found"}), 404
    if g.current_user.role != "admin" and rental.user_id != g.current_user.id:
        return jsonify({"success": False, "message": "Not authorized"}), 403
    return jsonify({"success": True, "rental": rental.to_dict()})
