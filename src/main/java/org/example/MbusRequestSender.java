//package org.example;
//
//import com.fazecast.jSerialComm.SerialPort;
//import java.io.IOException;
//
//public class MbusRequestSender {
//    private final SerialPort serialPort;
//    private final int RESPONSE_DELAY_MS;
//
//    public MbusRequestSender(SerialPort serialPort, int RESPONSE_DELAY_MS) {
//        this.serialPort = serialPort;
//        this.RESPONSE_DELAY_MS = RESPONSE_DELAY_MS;
//    }
//
//    // Construct Short frame
//    public void sendShortFrame(byte control, byte address) throws IOException, InterruptedException{
//        final byte START = 0x10;
//        final byte STOP = 0x16;
//        byte checksum = (byte) ((control & 0xFF) + (address & 0xFF));
//
//        byte[] requestFrame = {START, control, address, checksum, STOP};
//
//        sendRequest(requestFrame);
//    }
//
//
//
//    // Construct Long frame request
//    public void sendLongFrame(byte control, byte address, byte CI, int serialNumber) throws IOException, InterruptedException {
//        final byte START = 0x68;
//        final byte STOP = 0x16;
//
//        // Serial number as 4 bytes (LSB first)
//        byte[] serialBytes = new byte[4];
//        // Encode as BCD (the least significant digit first, little-endian)
//        serialBytes[0] = (byte)(((serialNumber) % 10) | (((serialNumber / 10) % 10) << 4));
//        serialBytes[1] = (byte)(((serialNumber / 100) % 10) | (((serialNumber / 1000) % 10) << 4));
//        serialBytes[2] = (byte)(((serialNumber / 10000) % 10) | (((serialNumber / 100000) % 10) << 4));
//        serialBytes[3] = (byte)(((serialNumber / 1000000) % 10) | (((serialNumber / 10000000) % 10) << 4));
//
//        // Payload = SerialNo + Manufacturer(FF FF) + Version(FF) + Medium(FF)
//        byte[] payload = new byte[] {
//                serialBytes[0], serialBytes[1], serialBytes[2], serialBytes[3],
//                (byte) 0xFF, (byte) 0xFF, // Manufacturer
//                (byte) 0xFF,              // Version
//                (byte) 0xFF               // Medium
//        };
//
//        int payloadLen = payload.length;
//        int length = 3 + payloadLen;     // control + address + CI + payload
//        int frameSize = length + 6;      // start/len/len/start/.../checksum/stop
//
//        byte[] requestFrame = new byte[frameSize];
//
//        // Build frame
//        requestFrame[0] = START;
//        requestFrame[1] = (byte) length;
//        requestFrame[2] = (byte) length;
//        requestFrame[3] = START;
//        requestFrame[4] = control;
//        requestFrame[5] = address;
//        requestFrame[6] = CI;
//
//        // Copy payload
//        System.arraycopy(payload, 0, requestFrame, 7, payloadLen);
//
//        // Checksum (from control up to last payload byte)
//        int checksum = 0;
//        for (int i = 4; i < 7 + payloadLen; i++) {
//            checksum += (requestFrame[i] & 0xFF);
//        }
//        requestFrame[7 + payloadLen] = (byte) (checksum & 0xFF);
//
//        // Stop
//        requestFrame[8 + payloadLen] = STOP;
//
//        // Send
//        sendRequest(requestFrame);
//    }
//
//
//    // Send prepared frame to the meter
//    private void sendRequest(byte[] requestFrame) throws IOException, InterruptedException {
//        if (serialPort == null) {
//            throw new IllegalStateException("Serial Port not set!");
//        }
//
//        if (requestFrame == null || requestFrame.length == 0) {
//            throw new IllegalStateException("Request not constructed!");
//        }
//
//        // Flush any leftover data
//        if (serialPort.bytesAvailable() > 0) {
//            serialPort.getInputStream().skip(serialPort.bytesAvailable());
//        }
//
//        int bytesWritten = serialPort.writeBytes(requestFrame, requestFrame.length);
//        if (bytesWritten != requestFrame.length) {
//            throw new IOException("Failed to send full request to meter.");
//        } else {
//            System.out.println("Request sent successfully: " + bytesToHex(requestFrame));
//        }
//
//        Thread.sleep(RESPONSE_DELAY_MS);
//    }
//
//    public String bytesToHex(byte[] requestFrame) {
//        StringBuilder stringBuilder =  new StringBuilder();
//
//        for(byte b : requestFrame) {
//            stringBuilder.append(String.format("%02X ", b & 0xFF));
//        }
//
//        return stringBuilder.toString().trim();
//    }
//}
