package utils;

import com.twilio.Twilio;
import com.twilio.rest.verify.v2.service.VerificationCheck;
import com.twilio.rest.verify.v2.service.Verification;
import java.util.Random;



public class TwilioApi {

    public static final String ACCOUNT_SID = "AC20f0b70dc5bf6c97d200185814328f65";
    public static final String AUTH_TOKEN = "4c921c83c57a6b9f209367cc1b145bbd";
    public static final String SERVICE_SID = "VA273d972b17a780d09028c13160bb1e59";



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

