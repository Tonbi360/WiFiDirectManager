package com.p2p.framework;

public interface WiFiDirectEvents {
    void onPeerFound(Peer peer);
    void onPeerLost(Peer peer);
    void onConnectionEstablished();
    void onConnectionDropped();
    void onDataReceived(byte[] data);
    void onError(String reason);
    void onStateChanged(ConnectionState newState);
}