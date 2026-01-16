package com.p2p.framework.handshake;

/**
 * The structured intent for a P2P connection.
 * This object is what moves between modules.
 */
public class HandshakeData {
    private final int version;
    private final String deviceName;
    private final String deviceAddress;
    private final String securityKey; // For future encryption handshake

    public HandshakeData(int version, String deviceName, String deviceAddress, String securityKey) {
        this.version = version;
        this.deviceName = deviceName;
        this.deviceAddress = deviceAddress;
        this.securityKey = securityKey;
    }

    public int getVersion() {
        return version;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public String getDeviceAddress() {
        return deviceAddress;
    }

    public String getSecurityKey() {
        return securityKey;
    }

    @Override
    public String toString() {
        return "HandshakeData{" +
                "v=" + version +
                ", name='" + deviceName + '\'' +
                ", addr='" + deviceAddress + '\'' +
                '}';
    }
}