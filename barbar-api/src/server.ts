import cors from 'cors';
import express from 'express';
import fs from 'fs';
import helmet from 'helmet';
import path from 'path';
import { initDatabase } from './config/db';
import { env } from './config/env';
import { apiRouter } from './routes/api.routes';

async function bootstrap() {
  await initDatabase();

  const app = express();
  app.use(helmet({ contentSecurityPolicy: false }));
  app.use(cors());
  app.use(express.json({ limit: '5mb' }));

  app.use('/api/v1', apiRouter);

  const previewPath = path.resolve(__dirname, '../../docs/barbar_ui_preview.html');
  const adminPath = path.resolve(__dirname, '../../docs/barbar_admin.html');

  app.get('/', (_req, res) => {
    res.setHeader('Cache-Control', 'no-store, no-cache, must-revalidate');
    if (fs.existsSync(previewPath)) {
      res.sendFile(previewPath);
      return;
    }
    res.json({ name: 'Barbar API', version: '1.0.0', docs: '/api/v1/health' });
  });

  app.get('/admin', (_req, res) => {
    res.setHeader('Cache-Control', 'no-store, no-cache, must-revalidate');
    if (fs.existsSync(adminPath)) {
      res.sendFile(adminPath);
      return;
    }
    res.status(404).json({ success: false, message: 'Super Admin dashboard not found' });
  });

  app.listen(env.port, '0.0.0.0', () => {
    console.log(`[Barbar API] Listening on http://localhost:${env.port} (API: http://localhost:${env.port}/api/v1)`);
  });
}

bootstrap();
