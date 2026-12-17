# =============================================================
# ReparTex — Image du frontend Angular
# Étape 1 : compilation avec Node   |   Étape 2 : service par Nginx
# =============================================================

# ---------- Étape 1 : build ----------
FROM node:20-alpine AS build
WORKDIR /build

COPY package.json package-lock.json ./
RUN npm install --no-audit --no-fund

COPY . .
RUN npm run build

# ---------- Étape 2 : serveur web ----------
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist/frontend/browser /usr/share/nginx/html

EXPOSE 80
