import { env } from '../config/env';

export interface WhatsappSendResult {
  delivered: boolean;
  provider: 'meta_whatsapp_cloud_api' | 'dev_mock';
  messageId?: string;
  error?: string;
}

/**
 * Sends a 6-digit authentication OTP via Meta WhatsApp Cloud API (Graph API v21.0).
 * Falls back gracefully to dev_mock when META_WA_ACCESS_TOKEN / META_WA_PHONE_NUMBER_ID are not set.
 */
export async function sendWhatsappOtpViaMeta(mobile10: string, otpCode: string): Promise<WhatsappSendResult> {
  const { apiVersion, phoneNumberId, accessToken, templateName, countryCode } = env.metaWhatsapp;
  const recipient = `${countryCode}${mobile10.replace(/\D/g, '')}`;

  if (!phoneNumberId || !accessToken) {
    console.log(`[Meta WhatsApp OTP - DEV MODE] To: +${recipient} | OTP: ${otpCode} (Configure META_WA_PHONE_NUMBER_ID & META_WA_ACCESS_TOKEN in .env for live delivery)`);
    return { delivered: true, provider: 'dev_mock', messageId: `dev_wa_${Date.now()}` };
  }

  const endpoint = `https://graph.facebook.com/${apiVersion}/${phoneNumberId}/messages`;
  const payload = {
    messaging_product: 'whatsapp',
    recipient_type: 'individual',
    to: recipient,
    type: 'template',
    template: {
      name: templateName,
      language: { code: 'en_US' },
      components: [
        {
          type: 'body',
          parameters: [{ type: 'text', text: otpCode }],
        },
        {
          type: 'button',
          sub_type: 'url',
          index: '0',
          parameters: [{ type: 'text', text: otpCode }],
        },
      ],
    },
  };

  try {
    const resp = await fetch(endpoint, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${accessToken}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(payload),
    });

    const data = (await resp.json()) as {
      messages?: Array<{ id: string }>;
      error?: { message?: string };
    };

    if (!resp.ok) {
      return {
        delivered: false,
        provider: 'meta_whatsapp_cloud_api',
        error: data.error?.message || `Meta API HTTP ${resp.status}`,
      };
    }

    return {
      delivered: true,
      provider: 'meta_whatsapp_cloud_api',
      messageId: data.messages?.[0]?.id,
    };
  } catch (err) {
    return {
      delivered: false,
      provider: 'meta_whatsapp_cloud_api',
      error: (err as Error).message,
    };
  }
}
