const fs = require('fs');
const path = require('path');
const mqtt = require('mqtt');
const axios = require('axios');
const express = require('express');

const MQTT_URL = process.env.MQTT_URL || 'mqtt://broker:1883';
const MQTT_TOPIC = process.env.MQTT_TOPIC || 'attendance/events';
const BACKEND_BASE_URL = process.env.BACKEND_BASE_URL || 'http://backend:8080';
const HTTP_PORT = parseInt(process.env.PORT || '3000', 10);

// If you later tighten backend security for IoT, forward this to backend.
const IOT_API_KEY = process.env.IOT_API_KEY || '';

const DATA_DIR = process.env.DATA_DIR || path.join(__dirname, 'data');
const QUEUE_FILE = path.join(DATA_DIR, 'queue.jsonl');

if (!fs.existsSync(DATA_DIR)) fs.mkdirSync(DATA_DIR, { recursive: true });
if (!fs.existsSync(QUEUE_FILE)) fs.writeFileSync(QUEUE_FILE, '', 'utf-8');

function appendQueue(item) {
  fs.appendFileSync(QUEUE_FILE, JSON.stringify(item) + '\n', 'utf-8');
}

function readQueue() {
  const content = fs.readFileSync(QUEUE_FILE, 'utf-8');
  return content
    .split('\n')
    .filter(Boolean)
    .map((line) => {
      try {
        return JSON.parse(line);
      } catch {
        return null;
      }
    })
    .filter(Boolean);
}

function overwriteQueue(items) {
  fs.writeFileSync(QUEUE_FILE, items.map((i) => JSON.stringify(i)).join('\n') + (items.length ? '\n' : ''), 'utf-8');
}

async function postAttendance(event) {
  const url = `${BACKEND_BASE_URL}/api/attendance/log`;
  const headers = IOT_API_KEY ? { 'X-IOT-KEY': IOT_API_KEY } : {};
  await axios.post(url, event, { headers, timeout: 5000 });
}

async function flushQueueOnce() {
  const items = readQueue();
  if (!items.length) return;

  const remaining = [];
  for (const item of items) {
    try {
      await postAttendance(item);
    } catch {
      remaining.push(item);
    }
  }
  overwriteQueue(remaining);
}

async function main() {
  // Best-effort replay on boot
  await flushQueueOnce();
  setInterval(() => flushQueueOnce().catch(() => {}), 10_000);

  // HTTP ingress (devices can POST here instead of MQTT)
  const app = express();
  app.use(express.json({ limit: '1mb' }));
  app.get('/health', (_req, res) => res.json({ ok: true }));
  app.post('/events', async (req, res) => {
    const evt = req.body;
    try {
      await postAttendance(evt);
      res.status(200).json({ ok: true });
    } catch {
      appendQueue(evt);
      res.status(202).json({ ok: true, queued: true });
    }
  });
  app.listen(HTTP_PORT, () => console.log(`HTTP gateway listening on :${HTTP_PORT}`));

  // MQTT ingress (optional)
  const client = mqtt.connect(MQTT_URL, { reconnectPeriod: 2000 });

  client.on('connect', () => {
    console.log(`Connected to MQTT: ${MQTT_URL}`);
    client.subscribe(MQTT_TOPIC, { qos: 1 }, (err) => {
      if (err) console.error('Subscribe error:', err);
      else console.log(`Subscribed to topic: ${MQTT_TOPIC}`);
    });
  });

  client.on('message', async (_topic, payload) => {
    const raw = payload.toString('utf-8');
    let evt;
    try {
      evt = JSON.parse(raw);
    } catch {
      console.warn('Invalid JSON event:', raw);
      return;
    }

    // Expected payload example:
    // {
    //   "employeeCode": "EMP-001",
    //   "type": "CHECK_IN",
    //   "eventTime": "2026-01-25T08:00:00",
    //   "siteId": "S1",
    //   "siteName": "HQ",
    //   "deviceId": "RFID-01"
    // }

    try {
      await postAttendance(evt);
    } catch (e) {
      // Resilience: local persistence when backend/network is down
      appendQueue(evt);
      console.warn('Failed to forward event; queued locally');
    }
  });

  client.on('error', (err) => console.error('MQTT error:', err));
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});

