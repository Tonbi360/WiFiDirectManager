package com.p2p.framework;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.p2p.WifiP2pDeviceList;
import android.net.wifi.p2p.WifiP2pManager;
import android.os.Looper;
import android.util.Log;

public class WiFiDirectManager {
    private static final String TAG = "WiFiDirectManager";

    private final Context context;
    private final WiFiDirectEvents listener;
    
    private final WifiP2pManager p2pManager;
    private final WifiP2pManager.Channel channel;
    private final WiFiDirectBroadcastReceiver receiver;
    private final IntentFilter intentFilter;

    private ConnectionState currentState = ConnectionState.IDLE;

    public WiFiDirectManager(Context context, WiFiDirectEvents listener) {
        this.context = context;
        this.listener = listener;

        this.p2pManager = (WifiP2pManager) context.getSystemService(Context.WIFI_P2P_SERVICE);
        this.channel = p2pManager.initialize(context, Looper.getMainLooper(), null);
        this.receiver = new WiFiDirectBroadcastReceiver(p2pManager, channel, this);

        this.intentFilter = new IntentFilter();
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION);
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION);
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION);
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION);
    }

    public void register() {
        context.registerReceiver(receiver, intentFilter);
    }

    public void unregister() {
        context.unregisterReceiver(receiver);
    }

    @SuppressLint("MissingPermission")
    public void startDiscovery() {
        updateState(ConnectionState.DISCOVERING);
        p2pManager.discoverPeers(channel, new WifiP2pManager.ActionListener() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Discovery Started");
            }

            @Override
            public void onFailure(int reason) {
                updateState(ConnectionState.FAILED);
                listener.onError("Discovery failed: " + reason);
            }
        });
    }

    protected void requestPeers() {
        @SuppressLint("MissingPermission")
        WifiP2pManager.PeerListListener peerListListener = peers -> {
            for (android.net.wifi.p2p.WifiP2pDevice device : peers.getDeviceList()) {
                listener.onPeerFound(new Peer(device.deviceName, device.deviceAddress));
            }
        };
        p2pManager.requestPeers(channel, peerListListener);
    }

    protected void handleConnectionChange(Intent intent) {
        // Logic for connection lifecycle will go here next
    }

    protected void updateState(ConnectionState newState) {
        this.currentState = newState;
        listener.onStateChanged(newState);
    }

    public ConnectionState getState() {
        return currentState;
    }
}