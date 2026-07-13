resource "google_sql_database_instance" "postgres" {
  name             = "argenti-postgres"
  database_version = "POSTGRES_16"
  region           = var.region

  settings {
    tier = var.sql_tier
    backup_configuration {
      enabled = true
    }
  }

  deletion_protection = false
}

resource "google_sql_database" "app_db" {
  name     = var.db_name
  instance = google_sql_database_instance.postgres.name
}

resource "google_sql_user" "app_user" {
  instance = google_sql_database_instance.postgres.name
  name     = var.db_user
  password = var.db_password
}