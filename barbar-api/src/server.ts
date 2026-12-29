import cors from 'cors';
import express from 'express';
import helmet from 'helmet';
import { initDatabase } from './config/db';
import { env } from './config/env';
import { apiRouter } from './routes/api.routes';

async function bootstrap() {
  await initDatabase();

  const app = express();
  app.use(helmet());
  app.use(cors());
  app.use(express.json({ limit: '2mb' }));

  app.use('/api/v1', apiRouter);

  app.get('/', (_req, res) => {
    res.json({ name: 'Barbar API', version: '1.0.0', docs: '/api/v1/health' });
  });

  app.listen(env.port, '0.0.0.0', () => {
    console.log(`[Barbar API] Listening on http://0.0.0.0:${env.port} (Android Emulator: http://10.0.2.2:${env.port}/api/v1)`);
  });
}

bootstrap();
