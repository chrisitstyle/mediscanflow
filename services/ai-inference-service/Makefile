# Helper commands for testing and dependency locking

PYTHON ?= python

LOCK_VENV := .venv-lock

.PHONY: lock-deps test clean-lock-venv

# Update uv.lock from pyproject.toml
lock-deps:
	uv lock

# Run the pytest test suite using the currently active Python environment
test:
	$(PYTHON) -m pytest

# Remove the lock environment left by the former pip workflow
clean-lock-venv:
	$(PYTHON) -c "import shutil; shutil.rmtree('$(LOCK_VENV)', ignore_errors=True)"
