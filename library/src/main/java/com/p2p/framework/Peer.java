package com.p2p.framework;

public class Peer {
    public final String deviceName;
    public final String deviceAddress;

    public Peer(String deviceName, String deviceAddress) {
        this.deviceName = deviceName;
        this.deviceAddress = deviceAddress;
    }
}