FROM node:20-alpine
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
COPY .env.docker .env.development
EXPOSE 8888
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
