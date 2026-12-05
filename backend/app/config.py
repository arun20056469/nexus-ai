from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_name: str = "NEXUS AI API"
    app_version: str = "0.1.0"
    database_url: str = "sqlite:///./nexus.db"
    data_file: str = "data/content_seed.json"
    default_user: str = "local"
    allowed_origins: str = "*"
    hybrid_alpha: float = 0.45
    mmr_lambda: float = 0.70

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")


settings = Settings()
