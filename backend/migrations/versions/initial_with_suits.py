"""Initial migration with suits instead of costumes.

Revision ID: initial_with_suits
Revises: None
Create Date: 2025-12-14 00:00:00.000000

"""
from alembic import op
import sqlalchemy as sa


# revision identifiers, used by Alembic.
revision = 'initial_with_suits'
down_revision = None
branch_labels = None
depends_on = None


def upgrade():
    # Create users table
    op.create_table('users',
                    sa.Column('id', sa.Integer(), nullable=False),
                    sa.Column('username', sa.String(
                        length=80), nullable=False),
                    sa.Column('password_hash', sa.String(
                        length=128), nullable=False),
                    sa.Column('role', sa.String(length=20), nullable=False),
                    sa.PrimaryKeyConstraint('id'),
                    sa.UniqueConstraint('username')
                    )

    # Create suits table
    op.create_table('suits',
                    sa.Column('id', sa.Integer(), nullable=False),
                    sa.Column('name', sa.String(length=120), nullable=False),
                    sa.Column('category', sa.String(length=80), nullable=True),
                    sa.Column('size', sa.String(length=50), nullable=True),
                    sa.Column('price', sa.Float(), nullable=False),
                    sa.Column('image_url', sa.String(
                        length=255), nullable=True),
                    sa.Column('available', sa.Boolean(), nullable=False),
                    sa.PrimaryKeyConstraint('id')
                    )

    # Create rentals table with suit_id instead of costume_id
    op.create_table('rentals',
                    sa.Column('id', sa.Integer(), nullable=False),
                    sa.Column('user_id', sa.Integer(), nullable=False),
                    sa.Column('suit_id', sa.Integer(), nullable=False),
                    sa.Column('rental_date', sa.DateTime(), nullable=False),
                    sa.Column('return_date', sa.DateTime(), nullable=True),
                    sa.Column('status', sa.String(length=30), nullable=False),
                    sa.ForeignKeyConstraint(['suit_id'], ['suits.id'], ),
                    sa.ForeignKeyConstraint(['user_id'], ['users.id'], ),
                    sa.PrimaryKeyConstraint('id')
                    )


def downgrade():
    op.drop_table('rentals')
    op.drop_table('suits')
    op.drop_table('users')
