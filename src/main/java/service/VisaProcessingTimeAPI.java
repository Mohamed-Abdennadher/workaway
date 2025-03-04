package service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class VisaProcessingTimeAPI {

    public static int getProcessingDays(String visaType, LocalDate submissionDate) {
        long daysElapsed = ChronoUnit.DAYS.between(submissionDate, LocalDate.now());
        int totalDays = getTotalProcessingTime(visaType);
        return Math.max(totalDays - (int) daysElapsed, 1);
    }

    public static int getTotalProcessingTime(String visaType) {
        switch (visaType.toLowerCase()) {
            case "visa":
                return 40;
            case "passport":
                return 30;
            case "id_card":
                return 10;
            default:
                return 0;
        }
    }
}