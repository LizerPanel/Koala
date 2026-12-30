import dotenv from 'dotenv';
dotenv.config();

const base = process.env.KOALA_BACKEND_URL || 'http://localhost:3000';
const token = process.env.KOALA_CLIENT_TOKEN || '';

async function main() {
  console.log('1) Checking backend health…');
  const health = await fetch(`${base}/health`);
  const healthData = await health.json();
  console.log('Health:', health.status, healthData);

  for (const provider of ['nvidia', 'gemini']) {
    console.log(`2) Testing ${provider}…`);
    if (provider === 'nvidia' && !process.env.NVIDIA_API_KEY) {
      console.log('SKIPPED: NVIDIA_API_KEY not configured'); continue;
    }
    if (provider === 'gemini' && !process.env.GEMINI_API_KEY) {
      console.log('SKIPPED: GEMINI_API_KEY not configured'); continue;
    }
    const response = await fetch(`${base}/v1/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'x-koala-client-token': token },
      body: JSON.stringify({ provider, message: 'Reply with exactly: KOALA API TEST OK' })
    });
    const data = await response.json();
    console.log(provider, response.status, data.text || data.error);
  }
}
main().catch(err => { console.error(err); process.exitCode = 1; });
