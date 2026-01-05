"""Remove old costumes table and keep only suits.

Revision ID: drop_costumes
Revises: 7f80b51ed47e
Create Date: 2025-12-14 00:00:00.000000

"""
from alembic import op
import sqlalchemy as sa


# revision identifiers, used by Alembic.
revision = 'drop_costumes'
down_revision = '7f80b51ed47e'
branch_labels = None
depends_on = None


def upgrade():
    # SQLite requires batch mode for constraint operations
    with op.batch_alter_table('rentals', schema=None) as batch_op:
        batch_op.drop_constraint('rentals_costume_id_fk', type_='foreignkey')

    # Drop the costumes table
    op.drop_table('costumes')


def downgrade():
    # Recreate the costumes table if needed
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
    # Recreate foreign key
    with op.batch_alter_table('rentals', schema=None) as batch_op:
        batch_op.create_foreign_key(
            'rentals_costume_id_fk', 'costumes', ['costume_id'], ['id'])
