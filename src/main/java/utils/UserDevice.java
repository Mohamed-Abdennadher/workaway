package utils;

import java.net.NetworkInterface;
import java.util.Base64;
import java.util.Enumeration;
import java.util.Formatter;
import java.io.IOException;


public class UserDevice {

    public static final String MAC = getMacAddress();


    public static String getMacAddress(){
        try {
            // Get all network interfaces on the system
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();

            // Iterate through each network interface
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();

                // Check if the network interface is up
                if (networkInterface.isUp()) {
                    byte[] macAddress = networkInterface.getHardwareAddress();

                    // valid mac
                    if (macAddress != null) {
                        StringBuilder sb = new StringBuilder();
                        String encodedMacAddress = Base64.getEncoder().encodeToString(macAddress); //base64 hashing
                        return encodedMacAddress;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Return null if no active MAC address is found
        return null;
    }

}
