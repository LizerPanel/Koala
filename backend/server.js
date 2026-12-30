import express from 'express';
import helmet from 'helmet';
import rateLimit from 'express-rate-limit';
import dotenv from 'dotenv';

dotenv.config();
const app = express();
app.use(helmet());
app.use(express.json({ limit: '32kb' }));
app.use(rateLimit({ windowMs: 60_000, limit: 30, standardHeaders: true, legacyHeaders: false }));

const port = Number(process.env.PORT || 3000);
const token = process.env.KOALA_CLIENT_TOKEN || '';

function auth(req, res, next) {
  if (!token || req.get('x-koala-client-token') !== token) {
    return res.status(401).json({ error: 'Unauthorized client' });
  }
  next();
}

app.get('/health', (_req, res) => res.json({
  ok: true,
  service: 'koala-backend',
  providers: {
    nvidiaConfigured: Boolean(process.env.NVIDIA_API_KEY),
    geminiConfigured: Boolean(process.env.GEMINI_API_KEY)
  }
}));

async function callNvidia(message) {
  const response = await fetch('https://integrate.api.nvidia.com/v1/chat/completions', {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${process.env.NVIDIA_API_KEY}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      model: process.env.NVIDIA_MODEL || 'nvidia/nemotron-3-ultra-550b-a55b',
      messages: [{ role: 'user', content: message }],
      temperature: 0.2,
      max_tokens: 700
    })
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(`NVIDIA API HTTP ${response.status}: ${data.detail || data.message || 'request failed'}`);
  return data.choices?.[0]?.message?.content || 'NVIDIA returned no text.';
}

async function callGemini(message) {
  const model = process.env.GEMINI_MODEL || 'gemini-2.0-flash';
  const response = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(process.env.GEMINI_API_KEY)}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ contents: [{ parts: [{ text: message }] }] })
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(`Gemini API HTTP ${response.status}: ${data.error?.message || 'request failed'}`);
  return data.candidates?.[0]?.content?.parts?.map(p => p.text || '').join('\n') || 'Gemini returned no text.';
}

app.post('/v1/chat', auth, async (req, res) => {
  const message = typeof req.body?.message === 'string' ? req.body.message.trim() : '';
  const provider = req.body?.provider === 'gemini' ? 'gemini' : 'nvidia';
  if (!message || message.length > 6000) return res.status(400).json({ error: 'message must be 1–6000 characters' });
  try {
    if (provider === 'nvidia') {
      if (!process.env.NVIDIA_API_KEY) return res.status(503).json({ error: 'NVIDIA provider is not configured' });
      return res.json({ provider, text: await callNvidia(message) });
    }
    if (!process.env.GEMINI_API_KEY) return res.status(503).json({ error: 'Gemini provider is not configured' });
    return res.json({ provider, text: await callGemini(message) });
  } catch (error) {
    return res.status(502).json({ error: String(error.message || 'Provider request failed') });
  }
});

app.listen(port, () => console.log(`Koala backend listening on ${port}`));
