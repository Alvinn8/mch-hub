# Mch Hub

An application for managing and viewing [mch](https://github.com/Alvinn8/mch) repositories.

## Installation
You need Docker with the Compose plugin. There is no need to clone this repository.

```sh
mkdir -p mch-hub/repos && cd mch-hub
curl -fLO https://raw.githubusercontent.com/Alvinn8/mch-hub/main/docker-compose.yml
curl -fL -o .env https://raw.githubusercontent.com/Alvinn8/mch-hub/main/.env.example
```

Edit `.env` and set `DB_PASSWORD`. Repositories are stored in the `repos` folder by default. If
you already have repositories somewhere else, set `REPOS_DIR` to that folder. The folder must
exist, otherwise the backend will not start.

Then start mch hub:

```sh
docker compose up -d
```

The application is available at http://localhost:6248/ on the same machine. Change
`HTTP_BIND` in `.env` to use another address or port.

To upgrade, run `docker compose pull && docker compose up -d`.

### Viewing repositories in-game (mch viewer)
Mch Hub runs mch viewer, a Minecraft server where players choose a repository
and a commit, and then see the world as it was in that commit. Join it on port
`25565`, or the port set as `MCH_VIEWER_PORT` in `.env`. The port must be open
in the firewall for others to join.

Cached game data is stored in the `minecraft-data` folder, with one folder per
Minecraft version. Those can be deleted to save space, and are generated again after a restart.

### Repositories in multiple places
`REPOS_DIR` is available inside the container as `/data/repos`. To use more folders, such as
a network drive, add them under `volumes` for `backend` in `docker-compose.yml`. There is a
commented-out example in the file.

Mch Hub sees the container paths, so a repository's storage path should be for example
`/data/repos/my-world` or `/data/storage-box/my-world`, not the path on the host.

For a network drive, use a folder inside the mount as the `source`, not the mount point
itself. That way the backend refuses to start if the drive is not mounted, instead of
seeing an empty folder.

### Behind an existing nginx
Keep the default `HTTP_BIND` and add a server block. WebSockets must be forwarded:

```nginx
server {
    listen 80;
    server_name mch.example.com;

    location / {
        proxy_pass http://127.0.0.1:6248;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 1h;
    }
}
```

Mch Hub must be served from the root of a domain or subdomain, not a sub-path.

### Building from source
From a clone of this repository, with a `.env` file:

```sh
docker compose -f docker-compose.yml -f docker-compose.build.yml up --build
```

## Stack
- Frontend: Vue, Vite, PrimeVue, Vue Router
- Backend: Spring Boot
- Database: PostgreSQL
- File Manager: [Alvinn8/ftp-client](https://github.com/Alvinn8/ftp-client)

## Local development
Run the frontend and backend on your host, but keep Postgres and file-manager (frontend+backend) in Docker.

### 1) Start Docker-only dependencies
Use the dedicated dev compose file:

```sh
docker compose -f docker-compose.dev.yml up --build
```

This starts:
- Postgres on `localhost:5432`
- File-manager backend on `localhost:8081`
- File-manager frontend on `localhost:9000`

### 2) Run the backend on your host
From `backend/`:

```sh
./gradlew bootRun
```

Backend runs on `http://localhost:8080` and connects to Postgres on `localhost:5432`.
An empty database is filled with demo data. Mch viewer runs on `localhost:25565`. Set
`MCH_VIEWER_PORT` to use another port, or `MCH_VIEWER_ENABLED=false` to not start it.

### 3) Run the frontend on your host
From `frontend/`:

```sh
pnpm install
pnpm dev
```

Frontend runs on `http://localhost:5173`.

Vite proxies `/api/*` to the backend (default `http://localhost:8080`) and `/file-manager/*` to the file
manager containers, using the same paths as `web/nginx.conf`. The file manager only works through
port 5173, not directly on port 9000.
