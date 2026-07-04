# ---- Build Stage ----
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci --silent
COPY . .
RUN npm run build

# ---- Production: copy built files to a volume for nginx ----
FROM alpine:3.19
WORKDIR /app
COPY --from=builder /app/dist /app/dist
# Use a simple script to copy files to shared volume on startup
CMD ["sh", "-c", "cp -r /app/dist/. /usr/share/nginx/html/ && echo 'Frontend files copied' && tail -f /dev/null"]
