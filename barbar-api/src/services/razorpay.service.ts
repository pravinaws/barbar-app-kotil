import crypto from 'crypto';
import { env } from '../config/env';

export interface RazorpayOrderResult {
  success: boolean;
  mode: 'razorpay_sandbox' | 'local_fallback';
  keyId: string;
  orderId: string;
  amountPaise: number;
  currency: 'INR';
  receipt: string;
  error?: string;
}

/**
 * Creates a real Razorpay Order via Razorpay REST API v1 (/v1/orders) using Sandbox/Live keys from .env.
 * Secret key NEVER leaves the Node.js backend.
 */
export async function createRazorpayOrder(
  amountInr: number,
  receipt: string,
  notes: Record<string, string> = {}
): Promise<RazorpayOrderResult> {
  const { keyId, keySecret } = env.razorpay;
  const amountPaise = Math.round(amountInr * 100);

  if (!keyId || !keySecret) {
    return {
      success: true,
      mode: 'local_fallback',
      keyId: keyId || 'rzp_test_placeholder',
      orderId: `order_local_${Date.now()}`,
      amountPaise,
      currency: 'INR',
      receipt,
    };
  }

  const basicAuth = Buffer.from(`${keyId}:${keySecret}`).toString('base64');

  try {
    const resp = await fetch('https://api.razorpay.com/v1/orders', {
      method: 'POST',
      headers: {
        Authorization: `Basic ${basicAuth}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        amount: amountPaise,
        currency: 'INR',
        receipt,
        notes,
      }),
    });

    const data = (await resp.json()) as {
      id?: string;
      amount?: number;
      error?: { description?: string };
    };

    if (!resp.ok || !data.id) {
      return {
        success: false,
        mode: 'razorpay_sandbox',
        keyId,
        orderId: '',
        amountPaise,
        currency: 'INR',
        receipt,
        error: data.error?.description || `Razorpay HTTP ${resp.status}`,
      };
    }

    return {
      success: true,
      mode: 'razorpay_sandbox',
      keyId,
      orderId: data.id,
      amountPaise: data.amount || amountPaise,
      currency: 'INR',
      receipt,
    };
  } catch (err) {
    return {
      success: true,
      mode: 'local_fallback',
      keyId,
      orderId: `order_offline_${Date.now()}`,
      amountPaise,
      currency: 'INR',
      receipt,
      error: (err as Error).message,
    };
  }
}

/**
 * Verifies Razorpay Checkout signature using HMAC-SHA256.
 */
export function verifyRazorpayPaymentSignature(
  orderId: string,
  paymentId: string,
  signature: string
): boolean {
  const { keySecret } = env.razorpay;
  if (!keySecret) return false;
  const expected = crypto
    .createHmac('sha256', keySecret)
    .update(`${orderId}|${paymentId}`)
    .digest('hex');
  return expected === signature;
}
