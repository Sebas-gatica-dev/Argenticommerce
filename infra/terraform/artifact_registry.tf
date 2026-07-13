resource "google_artifact_registry_repository" "containers" {
  location      = var.region
  repository_id = var.artifact_repo_id
  description   = "ArgentiCommerce Docker images"
  format        = "DOCKER"
}