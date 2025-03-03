package utils;

import com.twilio.Twilio;
import com.twilio.rest.verify.v2.service.VerificationCheck;
import com.twilio.rest.verify.v2.service.Verification;
import java.util.Random;



public class TwilioApi {

    public static final String ACCOUNT_SID = "ACc1baf9e769b18c47ed2f36845fbf1b71";
    public static final String AUTH_TOKEN = "112ffbc6e73b66af26e437d5c00e9477";
    public static final String SERVICE_SID = "VAc8a958c667cfaade1500feef92bc9a22";



    public static String VerificationCheckCode(String phoneNumber,String code ) {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        VerificationCheck verificationCheck = VerificationCheck.creator(
                        SERVICE_SID)
                .setTo("+216"+phoneNumber)
                .setCode(code)
                .create();

        return verificationCheck.getStatus();

    }

    public static void sendVerificationCode(String phoneNumber ) {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        Verification verification = Verification.creator(
                        SERVICE_SID,
                        "+216"+phoneNumber,
                        "sms")
                .create();

        System.out.println(verification.getSid());
    }
}

