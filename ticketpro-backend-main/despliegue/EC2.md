# Despliegue en EC2 con Docker

Servicios: MySQL + **evento (8080)** + **carrito (8081)** + usuarios (8084) + seguridad (8085).
`evento` y `carrito` se compilan dentro de Docker (no necesitan .jar previo).
`usuarios` y `seguridad` siguen necesitando su .jar (paso 1).

## 0. Crear la EC2 (una sola vez)
- AMI: Amazon Linux 2023, x86_64. Tamaño recomendado: **t3.small (2 GB) o t3.medium (4 GB)**.
  Con 1 GB (t2/t3.micro) agregue swap (ver al final) y espere que la compilación sea lenta.
- Security group, reglas de entrada:

| Tipo | Puerto | Origen |
|---|---|---|
| SSH | 22 | Mi IP |
| TCP personalizado | 8080, 8081, 8084, 8085 | Mi IP (o 0.0.0.0/0 si el frontend en S3 debe llamarlas desde cualquier lugar) |

- MySQL (3306) **no** se abre: solo lo ven los otros contenedores.
- Anote la **IPv4 pública**. Cambia si detiene e inicia la instancia (use una Elastic IP para fijarla).

## 1. Instalar Docker en la EC2 (una sola vez)
Conectarse desde PowerShell:

    ssh -i "C:\ruta\mi-clave.pem" ec2-user@IP_PUBLICA

Ya dentro de la EC2 (bash):

    sudo dnf update -y
    sudo dnf install -y docker git
    sudo systemctl enable --now docker
    sudo usermod -aG docker ec2-user
    exit

Volver a conectarse por SSH (para activar el grupo docker) e instalar Compose y Buildx:

    mkdir -p ~/.docker/cli-plugins
    curl -fSL "https://github.com/docker/compose/releases/latest/download/docker-compose-linux-$(uname -m)" -o ~/.docker/cli-plugins/docker-compose
    chmod +x ~/.docker/cli-plugins/docker-compose

    case "$(uname -m)" in
      x86_64) buildx_arch=amd64 ;;
      aarch64) buildx_arch=arm64 ;;
    esac
    curl -fL "https://github.com/docker/buildx/releases/download/v0.38.2/buildx-v0.38.2.linux-${buildx_arch}" -o /tmp/docker-buildx
    sudo mkdir -p /usr/local/lib/docker/cli-plugins
    sudo install -m 755 /tmp/docker-buildx /usr/local/lib/docker/cli-plugins/docker-buildx

    docker --version
    docker compose version
    docker buildx version

## 2. En tu PC: generar los .jar de usuarios y seguridad (desde la carpeta del proyecto)
    cd usuarios;   .\mvnw.cmd clean package -DskipTests;   cd ..
    cd seguridad;  .\mvnw.cmd clean package -DskipTests;   cd ..

(`evento` y `carrito` no necesitan este paso.)

## 3. En tu PC: subir el proyecto a la EC2 (PowerShell, desde la carpeta que CONTIENE ticketpro-backend-main)
    scp -i "C:\ruta\mi-clave.pem" -r ticketpro-backend-main ec2-user@IP_PUBLICA:~/ticketpro

## 4. En la EC2 (SSH)
    cd ~/ticketpro
    cp .env.example .env
    nano .env                      # completar las 3 variables; guardar con Ctrl+O, Enter, Ctrl+X
    docker compose config          # revisa que lea bien el .env
    docker compose up --build -d   # la primera vez tarda varios minutos
    docker compose ps              # los 5 servicios deben estar "Up"

En `.env`, `CORS_ORIGINS` es la URL de tu frontend (por ejemplo el sitio de S3), sin barra final.
Para probar el frontend local agregue también `http://localhost:5173`, separado por coma.

## 5. Probar
Desde la EC2:

    curl -i http://localhost:8080/api/eventos
    curl -i http://localhost:8081/api/carrito/prueba@correo.cl
    curl -i http://localhost:8084/api/ticketpro/usuarios

Desde tu PC (PowerShell):

    Invoke-RestMethod -Uri "http://IP_PUBLICA:8081/api/carrito/prueba@correo.cl"

## 6. Conectar el frontend
En el `.env` del frontend (y vuelva a compilar/subir a S3 si usa el build):

    VITE_API_EVENTOS=http://IP_PUBLICA:8080
    VITE_API_CARRITO=http://IP_PUBLICA:8081

## Útil
    docker compose logs --tail=100 carrito   # ver errores de un MS
    docker compose logs -f evento            # Ctrl+C para salir
    docker compose restart carrito           # reiniciar uno
    docker compose down                      # apagar todo (los datos de MySQL se conservan)
    docker compose up --build -d             # reconstruir tras cambiar código

Actualizar solo el carrito después de cambios (subiendo de nuevo la carpeta `carrito` o con `git pull`):

    docker compose up --build -d carrito

## Si la instancia tiene 1 GB de RAM (t2/t3.micro): agregar swap, una sola vez
    sudo dd if=/dev/zero of=/swapfile bs=128M count=16
    sudo chmod 600 /swapfile && sudo mkswap /swapfile && sudo swapon /swapfile
    echo '/swapfile swap swap defaults 0 0' | sudo tee -a /etc/fstab
    free -h
