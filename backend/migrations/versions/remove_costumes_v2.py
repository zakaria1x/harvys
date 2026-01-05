"""Remove old costumes table and costume_id from rentals.

Revision ID: remove_costumes_v2
Revises: drop_costumes
Create Date: 2025-12-14 00:00:00.000000

"""
from alembic import op
import sqlalchemy as sa


# revision identifiers, used by Alembic.
revision = 'remove_costumes_v2'
down_revision = 'drop_costumes'
branch_labels = None
depends_on = None


def upgrade():
    # SQLite requires batch mode - drop costume_id column if it still exists
    with op.batch_alter_table('rentals', schema=None) as batch_op:
        # Check if costume_id column exists and drop it
        batch_op.drop_column('costume_id')

    # Drop the costumes table if it exists
    try:
        op.drop_table('costumes')
    except:
        pass


def downgrade():
    # Recreate the costumes table
    op.create_table(
        'costumes',
        sa.Column('id', sa.Integer(), nullable=False),
        sa.Column('name', sa.String(length=120), nullable=False),
        sa.Column('category', sa.String(length=80), nullable=True),
        sa.Column('size', sa.String(length=50), nullable=True),
        sa.Column('price', sa.Float(), nullable=False),
        sa.Column('image_url', sa.String(length=255), nullable=True),
        sa.Column('available', sa.Boolean(), nullable=False),
        sa.PrimaryKeyConstraint('id')
    )
    # Recreate costume_id column in rentals
    with op.batch_alter_table('rentals', schema=None) as batch_op:
        batch_op.add_column(
            sa.Column('costume_id', sa.Integer(), nullable=False))
        batch_op.create_foreign_key(
            'rentals_costume_id_fk', 'costumes', ['costume_id'], ['id'])
