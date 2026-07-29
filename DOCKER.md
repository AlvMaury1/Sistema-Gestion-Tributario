# Guía Docker — Sistema Tributario Grupo 10

## Requisitos
- Docker Desktop instalado (Windows/Mac) o Docker Engine + Docker Compose (Linux).
- 4 GB de RAM libres.
- Puertos `3000` y `8080` disponibles en el host.

## Levantar el sistema

```bash
docker compose up -d --build
```

El primer arranque descarga imágenes base y compila el proyecto — toma **5-10 minutos**. Los arranques siguientes son casi instantáneos.

Verifica que ambos contenedores estén corriendo:

```bash
docker compose ps
```

## Acceder

- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **H2 Console** (opcional para inspeccionar la BD): http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:tributario`
  - User: `sa` — Password: (vacío)

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `Admin123!` | ADMINISTRADOR |
| `fiscalizador` | `Fiscal123!` | FISCALIZADOR |
| `servicios.andinos` | `Contribuyente123!` | CONTRIBUYENTE |
| `maria.quispe` | `Contribuyente123!` | CONTRIBUYENTE |
| `valle.verde` | `Contribuyente123!` | CONTRIBUYENTE |
| `juan.mamani`, `ana.rojas`, ...  | `Contribuyente123!` | 17 más generados por el seed |

## Detener

```bash
docker compose down
```

La base de datos es **H2 en memoria**: se resetea con cada `docker compose down` y vuelve al estado inicial (20 contribuyentes + 1.200 facturas históricas + 60 alertas de fiscalización pre-detectadas) al levantar de nuevo.

## Reconstruir tras cambios de código

```bash
docker compose up -d --build
```

Solo se recompila lo que cambió.

## Logs

```bash
docker compose logs -f backend
docker compose logs -f frontend
```

## Puertos personalizados

Si `3000` o `8080` están ocupados, edita `docker-compose.yml`:

```yaml
ports:
  - "3001:80"   # frontend en http://localhost:3001
  - "8081:8080" # backend en http://localhost:8081
```

Si cambias el puerto del backend, el frontend se sigue conectando internamente vía la red Docker (`http://backend:8080`), no hay que tocar más nada.
