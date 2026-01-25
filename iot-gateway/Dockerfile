FROM node:20-alpine

WORKDIR /app
COPY package.json package-lock.json* ./
RUN npm install --omit=dev
COPY . .

ENV DATA_DIR=/data
VOLUME ["/data"]

CMD ["npm","start"]

