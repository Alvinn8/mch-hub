# Serves the mch-hub frontend and the file manager frontend, and routes requests to
# the backends. Build with the repository root as the context.
ARG FTP_CLIENT_VERSION=0.5.12

# The output is static files, so always build on the native platform.
FROM --platform=$BUILDPLATFORM node:24-alpine AS build
WORKDIR /app
RUN corepack enable && corepack prepare pnpm@10.12.1 --activate
COPY frontend/package.json frontend/pnpm-lock.yaml ./
RUN pnpm install --frozen-lockfile
COPY frontend/ ./
ARG FTP_CLIENT_VERSION
RUN VITE_FILE_MANAGER_VERSION=$FTP_CLIENT_VERSION pnpm run build

FROM --platform=$BUILDPLATFORM ghcr.io/alvinn8/ftp-client-frontend:${FTP_CLIENT_VERSION} AS file-manager

FROM nginx:1.30-alpine
COPY --from=build /app/dist/ /usr/share/nginx/html/
COPY --from=file-manager /usr/share/nginx/html/ /usr/share/nginx/html/file-manager/
COPY file-manager/config.json /usr/share/nginx/html/file-manager/config.json
COPY web/nginx.conf /etc/nginx/nginx.conf
EXPOSE 80
