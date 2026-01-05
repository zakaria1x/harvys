"""Seed the database with sample data for testing and demo.

Usage (run from backend root directory):
  python -m scripts.seed_db

This script will:
1. Create sample users (admin and regular users)
2. Create sample suits with different categories
3. Skip insertion if data already exists (idempotent)
"""
from app import create_app
from extensions import db
from models import User, Suit
import sys
import os

# Add parent directory to path
parent_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
if parent_dir not in sys.path:
    sys.path.insert(0, parent_dir)


def seed_database():
    """Populate database with sample data."""
    app = create_app()

    with app.app_context():
        # Create tables if they don't exist
        db.create_all()

        print("Seeding database...")

        # Check if admin already exists (to avoid duplicates)
        admin = User.query.filter_by(username="admin").first()
        if not admin:
            admin = User(username="admin", role="admin")
            admin.set_password("admin123")
            db.session.add(admin)
            print("✓ Created admin user (username: admin, password: admin123)")
        else:
            print("✓ Admin user already exists")

        # Sample regular users
        users_data = [
            {"username": "john", "password": "john123"},
            {"username": "sarah", "password": "sarah123"},
            {"username": "mike", "password": "mike123"},
        ]

        for user_data in users_data:
            user = User.query.filter_by(username=user_data["username"]).first()
            if not user:
                user = User(username=user_data["username"], role="user")
                user.set_password(user_data["password"])
                db.session.add(user)
                print(
                    f"✓ Created user '{user_data['username']}' (password: {user_data['password']})")
            else:
                print(f"✓ User '{user_data['username']}' already exists")

        db.session.commit()

        # Sample suits
        suits_data = [
            {
                "name": "Classic Black Suit",
                "category": "Formal",
                "size": "L",
                "price": 150.0,
                "image_url": "https://via.placeholder.com/300?text=Black+Suit",
                "available": True,
            },
            {
                "name": "Charcoal Gray Suit",
                "category": "Formal",
                "size": "M",
                "price": 130.0,
                "image_url": "https://via.placeholder.com/300?text=Gray+Suit",
                "available": True,
            },
            {
                "name": "Navy Blue Suit",
                "category": "Formal",
                "size": "L",
                "price": 140.0,
                "image_url": "https://via.placeholder.com/300?text=Navy+Suit",
                "available": True,
            },
            {
                "name": "Brown Tweed Suit",
                "category": "Casual",
                "size": "M",
                "price": 110.0,
                "image_url": "https://via.placeholder.com/300?text=Tweed+Suit",
                "available": True,
            },
            {
                "name": "White Linen Suit",
                "category": "Summer",
                "size": "S",
                "price": 120.0,
                "image_url": "https://via.placeholder.com/300?text=Linen+Suit",
                "available": True,
            },
            {
                "name": "Maroon Velvet Suit",
                "category": "Formal",
                "size": "L",
                "price": 160.0,
                "image_url": "https://via.placeholder.com/300?text=Velvet+Suit",
                "available": True,
            },
        ]

        for suit_data in suits_data:
            suit = Suit.query.filter_by(name=suit_data["name"]).first()
            if not suit:
                suit = Suit(**suit_data)
                db.session.add(suit)
                print(
                    f"✓ Created suit '{suit_data['name']}' ({suit_data['category']}, ${suit_data['price']})")
            else:
                print(f"✓ Suit '{suit_data['name']}' already exists")

        db.session.commit()

        # Print summary
        user_count = User.query.count()
        suit_count = Suit.query.count()

        print("\n=== Database Summary ===")
        print(f"Total users: {user_count}")
        print(f"Total suits: {suit_count}")
        print("\n✓ Database seeding complete!")
        print("\nSample login credentials:")
        print("  Admin: username=admin, password=admin123")
        print("  User:  username=john, password=john123")


if __name__ == "__main__":
    seed_database()
