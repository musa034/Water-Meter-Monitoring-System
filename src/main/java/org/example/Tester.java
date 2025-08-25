package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * ================================================================
 *                   M-Bus Protocol Tester Program
 * ================================================================
 * This file contains a full test harness for your M-Bus program.
 *
 * -------------------------------
 * 💡 PURPOSE:
 * -------------------------------
 * This tester demonstrates how to:
 *   1. Open and configure a serial port.
 *   2. Send M-Bus short and long request frames.
 *   3. Read and parse an M-Bus response telegram.
 *
 * -------------------------------
 * 📦 CLASSES USED:
 * -------------------------------
 * - MbusPortManager:
 *     * Manages available serial ports.
 *     * List available ports
 *     * Configures, opens, and closes the selected port.
 *
 * - MbusRequestSender:
 *     * Sends short and long M-Bus request frames to the meter.
 *     * Input: Short frame -> control (C), address (A)
 *     * Input: Long frame -> control (C), address (A), Control information (CI), and payload.
 *     * Output: Request data is written to the serial port.
 *
 * - MbusResponseReader:
 *     * Reads raw byte responses from the serial port.
 *     * Determine whether it's short frame (ACK) or long frame (Actual response data)
 *     * Output: Printed to the console:
 *       -Number of bytes received (Long or Short frame)
 *       -The actual response bytes (long or short frame)
 *     * Then passes the long frame to the parser for decoding.
 *
 * - MbusTelegramParser:
 *     * Input: Response telegram frame
 *     * Interprets the raw M-Bus telegram (response frame).
 *     * Extracts values such as meter ID, manufacturer, version,
 *       medium, access number, status and volume.
 *
 * -------------------------------
 * 📝 NOTE:
 * -------------------------------
 * - If no M-Bus device is connected, the program may timeout
 *   or show "Port not opened" messages.
 *
 * ================================================================
 */
public class Tester {
    public static void main(String[] args) throws Exception {
        // Create core objects
        MbusPortManager portManager = new MbusPortManager();
//        MbusRequestSender requestSender = null;
        MbusResponseReader responseReader = null;
        MbusTelegramParser telegramParser = null;

        try {
            // Step 1: List available serial ports
            // Output: Console prints available COM ports (e.g., COM3, COM4)
            portManager.listAvailablePorts();

            // Step 2: Ask user to select which port to use
            // Input: User enters the port index from console
            portManager.selectPort();

            // Step 3: Configure port parameters (baud rate, parity, etc.)
            portManager.configurePort();

            // Step 4: Open the selected port
            portManager.openPort();

            // Initialize request sender with the open port
            // Takes in the selected serial port into which requests are written and ***"The Response delay (ms)"***.
//            requestSender = new MbusRequestSender(portManager.getSerialPort(), 5000);

            // Confirm if port is open
            if (portManager.isPortOpen()) {
                // -------------------------------
                // Send SHORT FRAME (Wake up slaves) SND_NKE
                // -------------------------------
//                requestSender.sendShortFrame((byte) 0x40, (byte) 0xFF);


                // -------------------------------
                // Send LONG FRAME (Select frame)
                // -------------------------------
                byte controlLong = (byte) 0x53;
                byte addressLong = (byte) 0xFD;
                byte CI = (byte) 0x52;
                int serialNumber = 25072045;
//                requestSender.sendLongFrame(controlLong, addressLong, CI, serialNumber);


                // -----------------------------------------------------------
                // Send SHORT FRAME (Request data from selected device) SND_UD
                // -----------------------------------------------------------
//                requestSender.sendShortFrame((byte) 0x5B, (byte) 0xFD);


                // -------------------------------
                // Read and Parse Response
                // -------------------------------
                telegramParser = new MbusTelegramParser();
                responseReader = new MbusResponseReader(portManager.getSerialPort(), telegramParser);
                responseReader.readResponse();

            } else {
                System.out.println("Port is not opened. Aborting request!");
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Always close port when done
            if (portManager.isPortOpen()) {
                portManager.closePort();
            }
        }


        // -------------------------------
        // Build database
        // -------------------------------
        Database database = new Database(telegramParser);
        database.initDatabase();
        assert telegramParser != null;
        database.insertMeter(
                telegramParser.getSerialNumber(),
                telegramParser.getManufacturer(),
                telegramParser.getVersion(),
                telegramParser.getMedium()
        );
        database.insertReading(
                telegramParser.getSerialNumber(),
                telegramParser.getAccessNumber(),
                telegramParser.getStatusText(),
                telegramParser.getTotalVolume(),
                telegramParser.getMeterTimestamp()
        );

    }
}