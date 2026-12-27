# syntax=docker/dockerfile:1
# Builds the SPA and serves it with nginx, which also proxies /api and /actuator to the backend.
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci --no-audit --no-fund
COPY . .
RUN npm run build && node compress-assets.mjs

FROM nginx:1.27-alpine
RUN sed -i '1i load_module modules/ngx_http_js_module.so;' /etc/nginx/nginx.conf
COPY home.js /etc/nginx/home.js
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY nginx-security-headers.conf /etc/nginx/snippets/security-headers.conf
COPY --from=build /app/dist /usr/share/nginx/html
COPY --from=build /app/brotli /usr/share/nginx/brotli
EXPOSE 80
