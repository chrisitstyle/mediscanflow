from config import SiloSettings, get_silo_settings


def test_silo_settings_read_storage_environment(monkeypatch):
    monkeypatch.setenv("SILO_ENDPOINT", "silo.test:9443")
    monkeypatch.setenv("SILO_ACCESS_KEY", "worker")
    monkeypatch.setenv("SILO_SECRET_KEY", "test-secret")
    monkeypatch.setenv("SILO_BUCKET", "test-scans")
    monkeypatch.setenv("SILO_SECURE", "true")

    assert get_silo_settings() == SiloSettings(
        endpoint="silo.test:9443",
        access_key="worker",
        secret_key="test-secret",
        bucket="test-scans",
        secure=True,
    )
