//package org.example;
//
//public class Main {
//    public static void main(String[] args) throws Exception {
//        MbusPortManager portManager = new MbusPortManager();
//        MbusRequestSender requestSender = null;
//        MbusResponseReader responseReader = null;
//        MbusTelegramParser telegramParser = null;
//
//        try {
//            portManager.listAvailablePorts();
//            portManager.selectPort();
//            portManager.configurePort();
//            portManager.openPort();
//
//            requestSender = new MbusRequestSender(portManager.getSerialPort(), 3000);
//
//            if (portManager.isPortOpen()) {
//                // Step 1: Initialization SND_NKE
//                requestSender.sendShortFrame((byte) 0x40, (byte) 0xFF);
//
//                // Step 2: Select frame
//                byte controlLong = (byte) 0x53;
//                byte addressLong = (byte) 0xFD;
//                byte CI = (byte) 0x52;
//
//                int serialNumber = 25072045;
//                requestSender.sendLongFrame(controlLong, addressLong, CI, serialNumber);
//
//
//                // Step 3: Send data from selected meter SND_UD
//                requestSender.sendShortFrame((byte) 0x53, (byte) 0xFD);
//
//
//                // Step 3: Read + Parse response
//                telegramParser = new MbusTelegramParser();
//                responseReader = new MbusResponseReader(portManager.getSerialPort(), telegramParser);
//                responseReader.readResponse();
//            } else {
//                System.out.println("Port is not opened. Aborting request!");
//            }
//
//        } catch (Exception e) {
//            System.err.println("Error: " + e.getMessage());
//            e.printStackTrace();
//        } finally {
//            if (portManager.isPortOpen()) {
//                portManager.closePort();
//            }
//        }
//    }
//}
