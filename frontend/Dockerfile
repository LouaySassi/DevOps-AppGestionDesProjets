# Angular dev server in a container (workshop setup, not for production).
# Angular 22 needs Node 22.22+ or 24.15+, so node:20 from the workshop is replaced by node:24.
FROM node:24-alpine
WORKDIR /app

# Optional corporate root CAs (e.g. a TLS-inspecting proxy): drop *.crt files in certs/ before building.
COPY certs/ /tmp/certs/
RUN cat /tmp/certs/*.crt > /usr/local/share/extra-ca.pem 2>/dev/null || touch /usr/local/share/extra-ca.pem
ENV NODE_EXTRA_CA_CERTS=/usr/local/share/extra-ca.pem

COPY package*.json ./
RUN npm ci
COPY . .
EXPOSE 4200
CMD ["npx", "ng", "serve", "--host", "0.0.0.0", "--port", "4200"]
