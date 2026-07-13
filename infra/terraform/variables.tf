variable "project_id" {
  description = "Google Cloud project id"
  type        = string
}

variable "region" {
  description = "Google Cloud region"
  type        = string
  default     = "southamerica-east1"
}

variable "artifact_repo_id" {
  description = "Artifact Registry repository id"
  type        = string
  default     = "argenti-commerce"
}

variable "db_name" {
  description = "Cloud SQL database name"
  type        = string
  default     = "argenti"
}

variable "db_user" {
  description = "Cloud SQL username"
  type        = string
  default     = "argenti"
}

variable "db_password" {
  description = "Cloud SQL password"
  type        = string
  sensitive   = true
}

variable "sql_tier" {
  description = "Cloud SQL machine tier"
  type        = string
  default     = "db-custom-1-3840"
}

variable "api_image" {
  description = "Container image for API"
  type        = string
}

variable "web_image" {
  description = "Container image for web"
  type        = string
}

variable "jwt_secret" {
  description = "JWT secret"
  type        = string
  sensitive   = true
}

variable "mp_access_token" {
  description = "Mercado Pago access token"
  type        = string
  default     = ""
  sensitive   = true
}

variable "mp_webhook_secret" {
  description = "Mercado Pago webhook secret"
  type        = string
  default     = ""
  sensitive   = true
}