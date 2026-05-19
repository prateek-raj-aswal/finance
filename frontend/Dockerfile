# =============================================================
# Stage 1 — Install dependencies
# =============================================================
FROM node:20.14-alpine AS deps

WORKDIR /app

# Copy only package manifests for layer caching
COPY package.json package-lock.json* ./

RUN npm ci

# =============================================================
# Stage 2 — Build
# =============================================================
FROM node:20.14-alpine AS builder

WORKDIR /app

COPY --from=deps /app/node_modules ./node_modules
COPY . .

# Build the Next.js app (standalone output required for stage 3)
ENV NEXT_TELEMETRY_DISABLED=1
RUN npm run build

# =============================================================
# Stage 3 — Runtime
# =============================================================
FROM node:20.14-alpine AS runner

WORKDIR /app

ENV NODE_ENV=production
ENV NEXT_TELEMETRY_DISABLED=1

# Create non-root user
RUN addgroup -S nodejs && adduser -S nextjs -G nodejs

# Copy only the standalone server output produced by Next.js
COPY --from=builder --chown=nextjs:nodejs /app/.next/standalone ./
COPY --from=builder --chown=nextjs:nodejs /app/.next/static ./.next/static
COPY --from=builder --chown=nextjs:nodejs /app/public ./public

USER nextjs

EXPOSE 3000

ENV HOSTNAME "0.0.0.0"
CMD ["node", "server.js"]
