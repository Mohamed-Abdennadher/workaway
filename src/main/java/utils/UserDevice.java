package utils;

import java.net.NetworkInterface;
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

                // Check if the network interface is up (connected)
                if (networkInterface.isUp()) {
                    byte[] macAddress = networkInterface.getHardwareAddress();

                    // If a valid MAC address is found, format and return it
                    if (macAddress != null) {
                        StringBuilder sb = new StringBuilder();
                        Formatter formatter = new Formatter(sb);

                        // Format the MAC address as a string
                        for (byte b : macAddress) {
                            formatter.format("%02X:", b);
                        }

                        // Remove trailing colon
                        sb.setLength(sb.length() - 1);
                        return sb.toString();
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
