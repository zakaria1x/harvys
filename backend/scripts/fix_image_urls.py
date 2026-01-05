"""Fix image URLs in the database to include proper file extensions."""
import sys
import os

# Add parent directory to path
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app import create_app
from models import Suit
from extensions import db

# Mapping of suit names to their image filenames
IMAGE_MAPPING = {
    "classic black suit": "blacksuit.jpg",
    "charcoal gray suit": "charcoal-grey-stretch.webp",
    "navy blue suit": "navyblue.webp",
    "brown tweed suit": "browntweed.webp",
    "white linen suit": "whitelinen.webp",
    "maroon velvet suit": "maroonvelvet.webp",
}

def fix_image_urls():
    app = create_app()
    with app.app_context():
        suits = Suit.query.all()
        
        for suit in suits:
            suit_name_lower = suit.name.lower()
            
            # Check if we have a mapping for this suit
            if suit_name_lower in IMAGE_MAPPING:
                filename = IMAGE_MAPPING[suit_name_lower]
                new_url = f"http://10.0.2.2:5000/static/images/{filename}"
                
                print(f"Updating {suit.name}:")
                print(f"  Old: {suit.image_url}")
                print(f"  New: {new_url}")
                
                suit.image_url = new_url
            else:
                print(f"No mapping found for: {suit.name}")
        
        db.session.commit()
        print("\n✅ Image URLs updated successfully!")
        
        # Show all suits with their new URLs
        print("\n📋 All suits:")
        for suit in Suit.query.all():
            status = "✅" if suit.image_url and suit.image_url.startswith("http://10.0.2.2") else "⚠️"
            print(f"{status} {suit.name}: {suit.image_url}")

if __name__ == "__main__":
    fix_image_urls()
