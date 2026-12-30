import { env } from '../config/env';

export interface WhatsappSendResult {
  delivered: boolean;
  provider: 'meta_whatsapp_cloud_api' | 'dev_mock';
  messageId?: string;
  recipient?: string;
  previewText?: string;
  error?: string;
}

export interface SalonBookingAlertPayload {
  salonName: string;
  ownerName: string;
  bookingCode: string;
  customerName: string;
  serviceMode: 'AT_HOME' | 'AT_SALON';
  servicesSummary: string;
  appointmentDate: string;
  slotTime: string;
  totalAmount: number;
  paymentMode: string;
}

/**
 * Sends a real-time New Booking alert on WhatsApp to the booked Salon Owner's mobile number
 * via Meta WhatsApp Cloud API (with dev_mock fallback when credentials are not configured).
 */
export async function sendSalonBookingAlertViaWhatsapp(
  ownerMobile10: string,
  details: SalonBookingAlertPayload
): Promise<WhatsappSendResult> {
  const { apiVersion, phoneNumberId, accessToken, countryCode } = env.metaWhatsapp;
  const cleanDigits = (ownerMobile10 || '').replace(/\D/g, '').slice(-10);
  const recipient = `${countryCode}${cleanDigits}`;
  const modeLabel = details.serviceMode === 'AT_HOME' ? 'At Home Visit' : 'At Salon';
  const bodyText = [
    `💈 New Barbar Booking (${details.bookingCode})`,
    `Salon: ${details.salonName}`,
    `Customer: ${details.customerName}`,
    `Mode: ${modeLabel}`,
    `Services: ${details.servicesSummary}`,
    `Slot: ${details.appointmentDate} at ${details.slotTime}`,
    `Amount: ₹${details.totalAmount} (${details.paymentMode})`,
    `Open Barbar Partner App to Accept & Verify OTP.`,
  ].join('\n');

  if (!phoneNumberId || !accessToken) {
    console.log(`[Meta WhatsApp Salon Alert - DEV MODE] To: +${recipient} (${details.ownerName}) | ${details.bookingCode} | ${details.servicesSummary}`);
    return {
      delivered: true,
      provider: 'dev_mock',
      messageId: `dev_wa_bk_${Date.now()}`,
      recipient: `+${recipient}`,
      previewText: bodyText,
    };
  }

  const endpoint = `https://graph.facebook.com/${apiVersion}/${phoneNumberId}/messages`;
  const payload = {
    messaging_product: 'whatsapp',
    recipient_type: 'individual',
    to: recipient,
    type: 'text',
    text: { preview_url: false, body: bodyText },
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
        recipient: `+${recipient}`,
        error: data.error?.message || `Meta API HTTP ${resp.status}`,
      };
    }
    return {
      delivered: true,
      provider: 'meta_whatsapp_cloud_api',
      messageId: data.messages?.[0]?.id,
      recipient: `+${recipient}`,
      previewText: bodyText,
    };
  } catch (err) {
    return {
      delivered: false,
      provider: 'meta_whatsapp_cloud_api',
      recipient: `+${recipient}`,
      error: (err as Error).message,
    };
  }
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
