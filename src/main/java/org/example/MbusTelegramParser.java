package org.example;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MbusTelegramParser {

    private String serialNumber;
    private String manufacturer;
    private int version;
    private String medium;
    private int accessNumber;
    private String statusText;
    private double totalVolume;
    private String systemTimestamp;
    private String meterTimestamp;

    public void parseTelegram(byte[] response) {
        if (response == null || response.length == 0) {
            System.err.println("Empty or null response telegram");
            return;
        }

        // --- System timestamp (when telegram was received) ---
        systemTimestamp = getSystemTimestamp();

        try {
            // --- Meter Header Info ---
            serialNumber = String.format("%02X%02X%02X%02X",
                    (response[10] & 0xFF),
                    (response[9] & 0xFF),
                    (response[8] & 0xFF),
                    (response[7] & 0xFF)
            );

            int manufacturerCode = ((response[12] & 0xFF) << 8) | (response[11] & 0xFF);
            manufacturer = decodeManufacturer(manufacturerCode);

            version = response[13] & 0xFF;

            int mediumCode = response[14] & 0xFF;
            medium = decodeMedium(mediumCode);

            accessNumber = response[15] & 0xFF;

            int statusCode = response[16] & 0xFF;
            statusText = decodeStatus(statusCode);

        } catch (Exception e) {
            System.err.println("Error parsing header: " + e.getMessage());
            serialNumber = "UNKNOWN";
            manufacturer = "UNKNOWN";
            medium = "UNKNOWN";
            statusText = "UNKNOWN";
        }

        // --- Parse Data Records ---
        int index = 19;

        while (index < response.length - 2) {
            int dif = response[index++] & 0xFF;
            int vif = response[index++] & 0xFF;

            int dataLen = getDataLenFromDIF(dif);
            if (index + dataLen > response.length) break; // safety check

            byte[] data = new byte[dataLen];
            for (int i = 0; i < dataLen; i++) {
                data[i] = response[index + i];
            }
            index += dataLen;

            // --- Check if this record is a Meter Timestamp ---
            if ((dif & 0x0F) == 0x0C && (vif & 0xFF) == 0x6D && dataLen == 6) {
                meterTimestamp = parseDateTimeBCD(data);
            }

            // Ensure timestamp is always set
            if (meterTimestamp == null) {
                meterTimestamp = systemTimestamp; // fallback
            }

            // --- Check if this record is the Total Volume ---
            else if ((vif & 0x7F) == 0x13) {
                long rawValue = 0;
                for (int i = 0; i < dataLen; i++) {
                    rawValue |= (long) (data[i] & 0xFF) << (8 * i);
                }
                double scale = getScaleFromVIF(vif);
                totalVolume = rawValue * scale;
            }
        }

        // --- Print only once per telegram ---
        System.out.println("===== WATER METER READING =====");
        System.out.println("Meter ID       : " + serialNumber);
        System.out.println("Manufacturer   : " + manufacturer);
        System.out.println("Version        : " + version);
        System.out.println("Meter type     : " + medium);
        System.out.println("Access Number  : " + accessNumber);
        System.out.println("Status         : " + statusText);
        System.out.println("Timestamp      : " + systemTimestamp);
        System.out.printf("Total Volume   : %.3f m³%n", totalVolume);
        System.out.println("================================");
    }

    // --- Utility Methods ---

    private String decodeManufacturer(int code) {
        try {
            char c1 = (char) (((code / 1024) & 0x1F) + 64);
            char c2 = (char) (((code / 32) & 0x1F) + 64);
            char c3 = (char) ((code & 0x1F) + 64);
            return "" + c1 + c2 + c3;
        } catch (Exception e) {
            return "UNK";
        }
    }

    private String decodeMedium(int mediumCode) {
        return switch (mediumCode) {
            case 0x07 -> "Water";
            case 0x06 -> "Heat";
            case 0x0C -> "Gas";
            default -> "Unknown";
        };
    }

    private String decodeStatus(int statusCode) {
        if (statusCode == 0x00) {
            return "OK";
        }

        StringBuilder sb = new StringBuilder();

        if ((statusCode & 0x80) != 0) sb.append("Application Busy; ");
        if ((statusCode & 0x40) != 0) sb.append("Application Error; ");
        if ((statusCode & 0x20) != 0) sb.append("Battery Low; ");
        if ((statusCode & 0x10) != 0) sb.append("Permanent Error; ");
        if ((statusCode & 0x08) != 0) sb.append("Temporary Error; ");
        if ((statusCode & 0x04) != 0) sb.append("Manufacturer Specific (Bit 2); ");
        if ((statusCode & 0x02) != 0) sb.append("Manufacturer Specific (Bit 1); ");
        if ((statusCode & 0x01) != 0) sb.append("Manufacturer Specific (Bit 0); ");

        return sb.toString().trim().replaceAll("; $", "");
    }

    private int getDataLenFromDIF(int dif) {
        return switch (dif & 0x0F) {
            case 0x00 -> 0;
            case 0x01 -> 1;
            case 0x02 -> 2;
            case 0x03 -> 3;
            case 0x04 -> 4;
            case 0x06 -> 6;
            case 0x08 -> 8;
            case 0x0C -> 6; // timestamp
            default -> 0;
        };
    }

    private double getScaleFromVIF(int vif) {
        if ((vif & 0x7F) == 0x13) return Math.pow(10, -3); // m³ × 10^-3
        return 1.0;
    }

    private String parseDateTimeBCD(byte[] bcd) {
        if (bcd.length < 6) return "Invalid timestamp";

        int year   = bcdToInt(bcd[0]) + 2000;
        int month  = bcdToInt(bcd[1]);
        int day    = bcdToInt(bcd[2]);
        int hour   = bcdToInt(bcd[3]);
        int minute = bcdToInt(bcd[4]);
        int second = bcdToInt(bcd[5]);

        return String.format("%02d-%02d-%04d %02d:%02d:%02d",
                day, month, year, hour, minute, second);
    }

    private int bcdToInt(byte b) {
        int high = (b >> 4) & 0x0F;
        int low  = b & 0x0F;
        return high * 10 + low;
    }

    // --- Getters so Database can read values ---
    private String getSystemTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date());
    }

    public String getSerialNumber() { return serialNumber; }
    public String getManufacturer() { return manufacturer; }
    public int getVersion() { return version; }
    public String getMedium() { return medium; }
    public int getAccessNumber() { return accessNumber; }
    public String getStatusText() { return statusText; }
    public double getTotalVolume() { return totalVolume; }
    public String getMeterTimestamp() { return meterTimestamp; }
}
