package service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.util.List;

public interface Crud<T> {
    void create(T obj) throws Exception;

    void update(T obj) throws Exception;

    void delete(int id) throws Exception;


    List<T> getAll() throws Exception;

    class SMSService {
        private static final String ACCOUNT_SID = "ACaf344d004a4577b5cd492f874c775179";
        private static final String AUTH_TOKEN = "28eae1d88be57239f806235f7d0a53b6";
        private static final String TWILIO_PHONE_NUMBER = "18573239369";

        public SMSService() {
            Twilio.init("ACaf344d004a4577b5cd492f874c775179", "28eae1d88be57239f806235f7d0a53b6");
        }

        public void sendSMS(String to, String message) {
            Message sms = (Message)Message.creator(new PhoneNumber(to), new PhoneNumber("18573239369"), message).create();
            System.out.println("✅ SMS envoyé à " + to + " avec ID : " + sms.getSid());
        }
    }
}
