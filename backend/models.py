"""SQLAlchemy models for users, suits and rentals.

Each model includes a `to_dict` helper used to serialize objects to JSON
for API responses.
"""
from datetime import datetime
from werkzeug.security import generate_password_hash, check_password_hash

from extensions import db


class User(db.Model):
    __tablename__ = "users"
    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(80), unique=True, nullable=False)
    password_hash = db.Column(db.String(128), nullable=False)
    role = db.Column(db.String(20), default="user", nullable=False)

    rentals = db.relationship("Rental", back_populates="user", lazy=True)

    def set_password(self, password: str):
        self.password_hash = generate_password_hash(password)

    def check_password(self, password: str) -> bool:
        return check_password_hash(self.password_hash, password)

    def to_dict(self):
        return {"id": self.id, "username": self.username, "role": self.role}


class Suit(db.Model):
    __tablename__ = "suits"
    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(120), nullable=False)
    category = db.Column(db.String(80), nullable=True)
    size = db.Column(db.String(50), nullable=True)
    price = db.Column(db.Float, nullable=False, default=0.0)
    image_url = db.Column(db.String(255), nullable=True)
    available = db.Column(db.Boolean, default=True, nullable=False)

    rentals = db.relationship("Rental", back_populates="suit", lazy=True)

    def to_dict(self):
        return {
            "id": self.id,
            "name": self.name,
            "category": self.category,
            "size": self.size,
            "price": self.price,
            "image_url": self.image_url,
            "available": self.available,
        }


class Rental(db.Model):
    __tablename__ = "rentals"
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey("users.id"), nullable=False)
    suit_id = db.Column(db.Integer, db.ForeignKey("suits.id"), nullable=False)
    rental_date = db.Column(
        db.DateTime, default=datetime.utcnow, nullable=False)
    return_date = db.Column(db.DateTime, nullable=True)
    status = db.Column(db.String(30), default="rented", nullable=False)

    user = db.relationship("User", back_populates="rentals")
    suit = db.relationship("Suit", back_populates="rentals")

    def to_dict(self):
        return {
            "id": self.id,
            "user_id": self.user_id,
            "suit_id": self.suit_id,
            "rental_date": self.rental_date.isoformat() if self.rental_date else None,
            "return_date": self.return_date.isoformat() if self.return_date else None,
            "status": self.status,
        }
