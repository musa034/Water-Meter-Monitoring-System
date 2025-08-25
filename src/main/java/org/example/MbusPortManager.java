package org.example;

import com.fazecast.jSerialComm.SerialPort;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MbusPortManager {
    private SerialPort[] ports;    // Array to store serial ports
    private SerialPort serialPort; // The actual serial port

    private static final int DEFAULT_BAUD_RATE = 2400;
    private static final int DEFAULT_DATA_BITS = 8;
    private static final int DEFAULT_STOP_BITS = SerialPort.ONE_STOP_BIT;
    private static final int DEFAULT_PARITY = SerialPort.EVEN_PARITY;
    private static final int DEFAULT_READ_TIMEOUT_MS = 5000;

    MbusPortManager() {

    }


    public List<String> listAvailablePorts() {
        // Define array of ports
        ports = SerialPort.getCommPorts();

        // Validate to check if there are available ports in the array "ports"
        if (ports.length == 0) {
            System.err.println("No serial port found.");
            return new ArrayList<>();
        } else {
            List<String> portNames = new ArrayList<>();

            // List available ports
            System.out.println("Available Serial Ports:");
            for (int i = 0; i < ports.length; i++) {
                String portName = ports[i].getSystemPortName();
                portNames.add(portName);
                System.out.printf("%d: %s \n", i + 1, ports[i].getSystemPortName());
            }

            return portNames;
        }
    }


    public void selectPort() {
        Scanner scanner = new Scanner(System.in);
        int portIndex;

        if (ports == null || ports.length == 0) {
            System.out.println("No ports available to select");
        }

        // Select port number
        System.out.print("\nSelect port number: ");
        portIndex = scanner.nextInt() - 1;

        // Validate to ensure correct port selection
        if (portIndex < 0 || portIndex >= ports.length) {
            System.err.println("Invalid selection.");
        }

        serialPort = ports[portIndex];
    }


    public void configurePort() {
        // Validate to check if serial port has been correctly assigned
        if (serialPort == null) {
            throw new IllegalStateException("Port not selected yet");
        }

        // M-Bus communication port configuration
        serialPort.setBaudRate(DEFAULT_BAUD_RATE);
        serialPort.setNumDataBits(DEFAULT_DATA_BITS);
        serialPort.setNumStopBits(DEFAULT_STOP_BITS);
        serialPort.setParity(DEFAULT_PARITY);
        serialPort.setComPortTimeouts(
                SerialPort.TIMEOUT_READ_BLOCKING, // Set read timeout mode, which tells the serial port to wait until all requested bytes are received or timeout expires
                DEFAULT_READ_TIMEOUT_MS,          // 5 second read timeout
                0                                 // 0 second write timeout
        );
    }


    public SerialPort getSerialPort() {
        return serialPort;
    }


    public void openPort() {
        if (!serialPort.openPort()) {
            System.err.println("Failed to open port.");
        }
        System.out.println("Port opened: " + serialPort.getSystemPortName());
    }


    public boolean isPortOpen() {
        if (serialPort == null) {
            return false;
        }

        return serialPort.isOpen();
    }


    public void closePort() {
        serialPort.closePort();
        System.out.println("\nSerial Port closed.");
    }


}
