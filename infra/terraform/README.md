# Terraform Skeleton

Objetivo: desplegar API y Web en Cloud Run, PostgreSQL en Cloud SQL, secretos en Secret Manager e imagenes en Artifact Registry.

## Flujo

1. Crear archivo de variables:

```bash
cp terraform.tfvars.example terraform.tfvars
```

2. Inicializar y planificar:

```bash
terraform init
terraform plan
```

3. Aplicar:

```bash
terraform apply
```

## Notas

- El archivo es un skeleton intencional para MVP.
- Para dominio custom multi-tenant por host, agregar HTTP(S) Load Balancer + serverless NEG sobre Cloud Run.
- Para seguridad productiva, restringir IAM invoker y usar autenticacion en servicios internos.