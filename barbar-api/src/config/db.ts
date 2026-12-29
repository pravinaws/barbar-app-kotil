import mysql, { Pool } from 'mysql2/promise';
import { env } from './env';

let pool: Pool | null = null;
let mysqlConnected = false;

export async function initDatabase(): Promise<boolean> {
  if (env.useMockDb) {
    console.log('[DB] Running in fast in-memory mode (USE_MOCK_DB=true). Set USE_MOCK_DB=false to connect MySQL.');
    return false;
  }

  try {
    pool = mysql.createPool({
      host: env.db.host,
      port: env.db.port,
      user: env.db.user,
      password: env.db.password,
      database: env.db.database,
      waitForConnections: true,
      connectionLimit: 10,
      queueLimit: 0,
    });
    const conn = await pool.getConnection();
    await conn.ping();
    conn.release();
    mysqlConnected = true;
    console.log(`[DB] Connected to MySQL (${env.db.host}:${env.db.port}/${env.db.database})`);
    return true;
  } catch (err) {
    console.warn('[DB] MySQL unavailable, falling back to in-memory store:', (err as Error).message);
    pool = null;
    mysqlConnected = false;
    return false;
  }
}

export function getPool(): Pool | null {
  return mysqlConnected ? pool : null;
}

export function isMysqlActive(): boolean {
  return mysqlConnected;
}
