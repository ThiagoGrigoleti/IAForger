# IAForger - Docker Setup Guide

This guide shows how to run the IAForger Spring Boot application using Docker.

## Prerequisites

Only **Docker** is required! No need for Java, Maven, or other tools.

- **Docker Desktop** (Windows/Mac): https://www.docker.com/products/docker-desktop/
- **Docker Engine** (Linux): https://docs.docker.com/engine/install/

## Quick Start

1. **Download the project** to your computer
2. **Open terminal/command prompt** in the project folder
3. **Run the application**:
   ```bash
   docker compose up
   ```

That's it! The application will be available at: **http://localhost:8080**

## What happens when you run it?

- Downloads and builds the Spring Boot app
- Starts MySQL database
- Starts RabbitMQ message broker
- Connects everything together
- Exposes the web interface on port 8080

## Stopping the application

Press `Ctrl+C` in the terminal, or run:
```bash
docker compose down
```

## Accessing services

- **Web Application**: http://localhost:8080
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **MySQL Database**: localhost:3306 (myuser/secret)

## Troubleshooting

### Port already in use
If you get port errors, stop other services using those ports:
```bash
docker compose down
```

### Rebuild after code changes
```bash
docker compose up --build
```

### View logs
```bash
docker compose logs iaforger-app
```

### Clean restart
```bash
docker compose down -v
docker compose up
```

## Commands Summary

| Command | Description |
|---------|-------------|
| `docker compose up` | Start all services |
| `docker compose up -d` | Start in background |
| `docker compose down` | Stop all services |
| `docker compose down -v` | Stop and remove data |
| `docker compose logs` | View all logs |
| `docker compose ps` | Show running containers |

## No Java/Maven Required!

With Docker, you don't need to install:
- ❌ Java JDK
- ❌ Maven
- ❌ Environment variables
- ❌ Complex setup

Just Docker and you're ready to go! 🚀
