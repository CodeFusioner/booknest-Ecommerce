# =============================================================
# Dockerfile - React Frontend
# =============================================================
#
# Multi-stage build:
# Stage 1 (builder): npm install + npm run build → creates /build folder
# Stage 2 (nginx):   Serve the static /build folder with Nginx web server
#
# Result: A tiny Nginx image serving the compiled React app
# =============================================================

# ── Stage 1: Build React app ──────────────────────────────────
FROM node:18-alpine AS builder

WORKDIR /app

# Copy package.json first for dependency caching
COPY package.json package-lock.json* ./
RUN npm install

# Copy source code and build
COPY . .
RUN npm run build

# ── Stage 2: Serve with Nginx ─────────────────────────────────
FROM nginx:alpine

# Copy the compiled React build from stage 1
COPY --from=builder /app/build /usr/share/nginx/html

# Copy custom Nginx config for React Router support
# (Without this, refreshing a React page like /books gives 404)
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
