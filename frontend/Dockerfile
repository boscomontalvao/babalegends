# syntax=docker/dockerfile:1

FROM node:24-alpine AS build
WORKDIR /app

# Instala dependencias em camada separada para aproveitar cache entre builds
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npx ng build --configuration production

FROM nginx:alpine
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

EXPOSE 80
