# Build stage
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# Production stage
FROM node:20-alpine AS runner
WORKDIR /app
COPY --from=builder /app/dist ./dist
RUN chown -R 1000:1000 /app
USER 1000
EXPOSE 4000
ENV PORT=4000
CMD ["node", "dist/final-supplementation-ui/server/server.mjs"]
