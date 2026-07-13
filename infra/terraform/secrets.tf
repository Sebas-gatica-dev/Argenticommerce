resource "google_secret_manager_secret" "jwt_secret" {
  secret_id = "argenti-jwt-secret"
  replication {
    auto {}
  }
}

resource "google_secret_manager_secret_version" "jwt_secret_latest" {
  secret      = google_secret_manager_secret.jwt_secret.id
  secret_data = var.jwt_secret
}

resource "google_secret_manager_secret" "mp_access_token" {
  secret_id = "argenti-mp-access-token"
  replication {
    auto {}
  }
}

resource "google_secret_manager_secret_version" "mp_access_token_latest" {
  secret      = google_secret_manager_secret.mp_access_token.id
  secret_data = var.mp_access_token
}

resource "google_secret_manager_secret" "mp_webhook_secret" {
  secret_id = "argenti-mp-webhook-secret"
  replication {
    auto {}
  }
}

resource "google_secret_manager_secret_version" "mp_webhook_secret_latest" {
  secret      = google_secret_manager_secret.mp_webhook_secret.id
  secret_data = var.mp_webhook_secret
}