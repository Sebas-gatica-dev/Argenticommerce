locals {
  db_url = "jdbc:postgresql:///${var.db_name}?cloudSqlInstance=${google_sql_database_instance.postgres.connection_name}&socketFactory=com.google.cloud.sql.postgres.SocketFactory"
}

resource "google_cloud_run_v2_service" "api" {
  name     = "argenti-api"
  location = var.region

  template {
    containers {
      image = var.api_image
      env {
        name  = "DB_URL"
        value = local.db_url
      }
      env {
        name  = "DB_USER"
        value = var.db_user
      }
      env {
        name  = "DB_PASSWORD"
        value = var.db_password
      }
      env {
        name = "JWT_SECRET"
        value_source {
          secret_key_ref {
            secret  = google_secret_manager_secret.jwt_secret.secret_id
            version = "latest"
          }
        }
      }
      env {
        name = "MP_ACCESS_TOKEN"
        value_source {
          secret_key_ref {
            secret  = google_secret_manager_secret.mp_access_token.secret_id
            version = "latest"
          }
        }
      }
      env {
        name = "MP_WEBHOOK_SECRET"
        value_source {
          secret_key_ref {
            secret  = google_secret_manager_secret.mp_webhook_secret.secret_id
            version = "latest"
          }
        }
      }
      env {
        name  = "WEB_ORIGIN"
        value = "https://argenti-web-PLACEHOLDER.a.run.app"
      }
    }

    volumes {
      name = "cloudsql"
      cloud_sql_instance {
        instances = [google_sql_database_instance.postgres.connection_name]
      }
    }
  }
}

resource "google_cloud_run_v2_service" "web" {
  name     = "argenti-web"
  location = var.region

  template {
    containers {
      image = var.web_image
      env {
        name  = "NEXT_PUBLIC_API_URL"
        value = google_cloud_run_v2_service.api.uri
      }
    }
  }
}

resource "google_cloud_run_v2_service_iam_member" "api_public" {
  name     = google_cloud_run_v2_service.api.name
  location = google_cloud_run_v2_service.api.location
  role     = "roles/run.invoker"
  member   = "allUsers"
}

resource "google_cloud_run_v2_service_iam_member" "web_public" {
  name     = google_cloud_run_v2_service.web.name
  location = google_cloud_run_v2_service.web.location
  role     = "roles/run.invoker"
  member   = "allUsers"
}
