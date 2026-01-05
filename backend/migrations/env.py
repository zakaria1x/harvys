"""Alembic migration environment for Flask-Migrate.

This file is created so `flask db upgrade` and other Alembic commands
can find a migration environment. It uses the Flask app's SQLAlchemy
metadata (via Flask-Migrate) as `target_metadata` so autogenerate works.
"""
from __future__ import with_statement

import os
from logging.config import fileConfig
from alembic import context
from flask import current_app

# this is the Alembic Config object, which provides
# access to the values within the .ini file in use.
config = context.config

# Interpret the config file for Python logging if the file exists.
if config.config_file_name is not None:
    cfg_path = config.config_file_name
    # If a relative path is provided, make it absolute relative to the
    # Alembic script location to be more robust.
    if not os.path.isabs(cfg_path):
        cfg_path = os.path.join(os.path.dirname(__file__), cfg_path)

    if os.path.exists(cfg_path):
        fileConfig(cfg_path)
    else:
        # don't raise; Alembic may be invoked with an alternate ini location
        # and Flask's logging configuration will be used instead.
        import logging
        logging.getLogger(__name__).warning(
            "Alembic config file for logging not found: %s; skipping fileConfig",
            config.config_file_name,
        )

# Import the model's MetaData object for 'autogenerate' support
target_metadata = None
try:
    target_metadata = current_app.extensions['migrate'].db.metadata
except Exception:
    # If current_app is not set or migrate extension missing, leave as None
    target_metadata = None


def run_migrations_offline():
    """Run migrations in 'offline' mode.

    This configures the context with just a URL and not an Engine,
    though an Engine is acceptable here as well. By skipping the Engine
    we don't need a DBAPI to be available.
    """
    url = current_app.config.get('SQLALCHEMY_DATABASE_URI')
    context.configure(
        url=url, target_metadata=target_metadata, literal_binds=True)

    with context.begin_transaction():
        context.run_migrations()


def run_migrations_online():
    """Run migrations in 'online' mode."""
    # use the application's engine
    connectable = current_app.extensions['migrate'].db.engine

    with connectable.connect() as connection:
        context.configure(connection=connection,
                          target_metadata=target_metadata)

        with context.begin_transaction():
            context.run_migrations()


if context.is_offline_mode():
    run_migrations_offline()
else:
    run_migrations_online()
