package service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import com.twilio.exception.ApiException;

public class WhatsAppService {
    // Twilio Credentials (Replace with your actual credentials)
    private static final String ACCOUNT_SID = "AC5f0a51945051fd8b829804e9397fc0a3";
    private static final String AUTH_TOKEN = "ea30b9b5d1c08b14862239acb546aadc"; // ⚠ Regenerate Your Token
    private static final String TWILIO_WHATSAPP_NUMBER = "whatsapp:+14155238886";  // Twilio Sandbox Number

    public WhatsAppService() {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
    }

    public void sendWhatsAppMessage(String recipientNumber, String messageBody) {
        if (!recipientNumber.startsWith("+")) {
            recipientNumber = "+216" + recipientNumber;
        }

        try {
            Message message = Message.creator(
                    new PhoneNumber("whatsapp:" + recipientNumber),
                    new PhoneNumber(TWILIO_WHATSAPP_NUMBER),
                    messageBody
            ).create();

            System.out.println("✅ WhatsApp Message Sent: " + message.getSid());

            // Wait 2 seconds before sending the next message (Rate Limiting)
            Thread.sleep(2000);

        } catch (ApiException e) {
            System.err.println("❌ Error sending WhatsApp message: " + e.getMessage());

            if (e.getCode() == 63038) {
                System.out.println("⚠ Upgrade your Twilio account to increase the daily limit.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    // Method to check message status
    public static void checkMessageStatus(String messageSid) {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        try {
            Message message = Message.fetcher(messageSid).fetch();
            System.out.println("🔎 Message Status: " + message.getStatus());
        } catch (Exception e) {
            System.err.println("❌ Failed to check message status: " + e.getMessage());
        }
    }
}
