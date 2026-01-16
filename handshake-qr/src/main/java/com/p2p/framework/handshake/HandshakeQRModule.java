package com.p2p.framework.handshake;

public class HandshakeQRModule {
    private final HandshakeEncoder encoder;
    private final HandshakeDecoder decoder;

    public HandshakeQRModule() {
        this.encoder = new HandshakeEncoder();
        this.decoder = new HandshakeDecoder();
    }

    public String createPayload(HandshakeData data) {
        return encoder.encode(data);
    }

    public HandshakeData parsePayload(String raw) {
        return decoder.decode(raw);
    }
}