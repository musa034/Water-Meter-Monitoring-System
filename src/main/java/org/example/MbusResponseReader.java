package org.example;

import com.fazecast.jSerialComm.SerialPort;

public class MbusResponseReader{
    MbusTelegramParser telegramParser;
    private final SerialPort serialPort;
    private byte[] response;

    MbusResponseReader(SerialPort serialPort, MbusTelegramParser telegramParser) {
        this.serialPort = serialPort;
        this.telegramParser = telegramParser;
    }

    public void readResponse() {
        // Check for available bytes that arrived in serial port
//        int available = serialPort.bytesAvailable();
//        if(available <= 0) {
//            System.out.println("\nSorry, No response from this device");
//            return;
//        }

         // Read response
//        response = new byte[available];
        response = new byte[] {
                (byte)0x68, (byte)0x23, (byte)0x23, (byte)0x68,
                (byte)0x08, (byte)0x01, (byte)0x72, (byte)0x45,
                (byte)0x20, (byte)0x07, (byte)0x25, (byte)0x73,
                (byte)0x51, (byte)0x05, (byte)0x07, (byte)0x12,
                (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x04,
                (byte)0x13, (byte)0x43, (byte)0x00, (byte)0x00,
                (byte)0x00, (byte)0x02, (byte)0xFD, (byte)0x17,
                (byte)0xFF, (byte)0xFF, (byte)0x02, (byte)0xFD,
                (byte)0x61, (byte)0x00, (byte)0x00, (byte)0x01,
                (byte)0xFD, (byte)0x1F, (byte)0x01, (byte)0x04,
                (byte)0x16
        };

//        response = new byte[] {
//                (byte) 0x68, (byte) 0x23, (byte) 0x23, (byte) 0x68,
//                (byte) 0x08, (byte) 0x01, (byte) 0x72,
//                (byte) 0x45, (byte) 0x20, (byte) 0x07, (byte) 0x25,
//                (byte) 0x73, (byte) 0x51,
//                (byte) 0x05,
//                (byte) 0x21,
//                (byte) 0xD6,
//                (byte) 0x10,
//                (byte) 0x00, (byte) 0x00, (byte) 0x04, (byte) 0x13,
//                (byte) 0x43, (byte) 0x00, (byte) 0x00, (byte) 0x00,
//                (byte) 0x02, (byte) 0xFD, (byte) 0x17,
//                (byte) 0xFF, (byte) 0xFF,
//                (byte) 0x02, (byte) 0xFD, (byte) 0x61,
//                (byte) 0x00, (byte) 0x00,
//                (byte) 0x01, (byte) 0xFD, (byte) 0x1F,
//                (byte) 0x01, (byte) 0xC8,
//                (byte) 0x16
//        };
//        int bytesRead = serialPort.readBytes(response, response.length);
//        if(bytesRead <= 0) {
//            System.out.println("\nFailed to read from device");
//            return;
//        }

        // Check stop byte
        if(response[response.length - 1] != 0x16) {
            System.out.println("Invalid frame. Missing stop byte.");
            return;
        }
        handleLongFrame(response);


        // Detect response frame type and prints it to the console
//        if(response[0] == 0x10) {
//           System.out.printf("\nDevice short frame response (%d bytes): ", bytesRead);
//            System.out.println("ACK/Control: ");
//            printHex(response);
//            handleShortFrame(response);
//            System.out.println();
//        }
//        else if (response[0] == 0x68) {
//            System.out.printf("\nDevice long frame response (%d bytes): ", bytesRead);
//            System.out.println("Long frame data:");
//            printHex(response);
//            handleLongFrame(response);
//            System.out.println();
//        }else {
//            System.out.printf("\nUnknown frame type (%d bytes): ", bytesRead);
//        }
    }

    public void handleShortFrame(byte[] frame) {
        if(frame.length == 5 || frame[frame.length - 1] == 0x16) {
            System.out.println("ACK received.");
        }else {
            System.out.println("Invalid short frame");
        }
    }

    public void handleLongFrame(byte[] frame) {
        if(frame[frame.length - 1] != 0x16) {
            System.out.println("Invalid long frame.");
            return;
        }
        telegramParser.parseTelegram(frame);
    }

    // Print response frame
    public void printHex(byte[] response) {
        for(byte b : response) {
            System.out.printf("%02X ", b);
        }
    }
}
