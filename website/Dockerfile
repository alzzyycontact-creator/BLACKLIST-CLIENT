# BlackList web — VPS imajı (Node 22, ARM64/x86_64 uyumlu)
# Build:  docker build -t blacklist-web website/
# Çalıştır: DATA_DIR volume ile, bkz. deploy/docker-compose.yml
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM node:22-alpine
WORKDIR /app
ENV NODE_ENV=production
COPY package.json package-lock.json ./
RUN npm ci --omit=dev
COPY vps.mjs ./
COPY scripts/publish-release-vps.mjs ./scripts/publish-release-vps.mjs
COPY worker ./worker
COPY migrations ./migrations
COPY --from=build /app/dist ./dist
RUN mkdir -p /data/downloads
VOLUME ["/data"]
ENV DATA_DIR=/data
EXPOSE 8080
CMD ["node", "vps.mjs"]
