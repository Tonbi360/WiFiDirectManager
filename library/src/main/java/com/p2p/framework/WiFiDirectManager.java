package com.p2p.framework;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.NetworkInfo;
import android.net.wifi.p2p.WifiP2pConfig;
import android.net.wifi.p2p.WifiP2pInfo;
import android.net.wifi.p2p.WifiP2pManager;
import android.os.Looper;
import android.util.Log;

public class WiFiDirectManager implements WifiP2pManager.ConnectionInfoListener {
    private static final String TAG = "WiFiDirectManager";

    private final Context context;
    private final WiFiDirectEvents listener;
    
    private final WifiP2pManager p2pManager;
    private final WifiP2pManager.Channel channel;
    private final WiFiDirectBroadcastReceiver receiver;
    private final IntentFilter intentFilter;

    private ConnectionState currentState = ConnectionState.IDLE;
    private WifiP2pInfo connectionInfo;
    
    // The byte transport layer
    private SocketTransport transport;

    public WiFiDirectManager(Context context, WiFiDirectEvents listener) {
        this.context = context;
        this.listener = listener;

        this.p2pManager = (WifiP2pManager) context.getSystemService(Context.WIFI_P2P_SERVICE);
        this.channel = p2pManager.initialize(context, Looper.getMainLooper(), null);
        this.receiver = new WiFiDirectBroadcastReceiver(p2pManager, channel, this);
        
        // Initialize the transport
        this.transport = new SocketTransport(listener);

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

    @SuppressLint("MissingPermission")
    public void connect(Peer peer) {
        updateState(ConnectionState.CONNECTING);
        WifiP2pConfig config = new WifiP2pConfig();
        config.deviceAddress = peer.deviceAddress;

        p2pManager.connect(channel, config, new WifiP2pManager.ActionListener() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Connection initiation successful");
            }

            @Override
            public void onFailure(int reason) {
                updateState(ConnectionState.FAILED);
                listener.onError("Connection failed: " + reason);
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
        NetworkInfo networkInfo = intent.getParcelableExtra(WifiP2pManager.EXTRA_NETWORK_INFO);
        
        if (networkInfo != null && networkInfo.isConnected()) {
            p2pManager.requestConnectionInfo(channel, this);
        } else {
            if (currentState != ConnectionState.IDLE) {
                if (transport != null) transport.close();
                updateState(ConnectionState.DISCONNECTED);
                listener.onConnectionDropped();
            }
        }
    }

    @Override
    public void onConnectionInfoAvailable(WifiP2pInfo info) {
        this.connectionInfo = info;
        
        if (info.groupFormed) {
            updateState(ConnectionState.CONNECTED);
            Log.d(TAG, "Group Formed. Is GO: " + info.isGroupOwner + " Host: " + info.groupOwnerAddress.getHostAddress());
            
            // Logic: Group Owner becomes Server, Client connects to Host Address
            if (info.isGroupOwner) {
                transport.startServer();
            } else {
                transport.startClient(info.groupOwnerAddress.getHostAddress());
            }
            
            listener.onConnectionEstablished();
        }
    }

    public void send(byte[] data) {
        if (transport != null) {
            transport.send(data);
        }
    }

    public void disconnect() {
        if (transport != null) transport.close();
        p2pManager.removeGroup(channel, new WifiP2pManager.ActionListener() {
            @Override
            public void onSuccess() {
                updateState(ConnectionState.IDLE);
            }

            @Override
            public void onFailure(int reason) {
                Log.e(TAG, "Disconnect failed: " + reason);
            }
        });
    }

    protected void updateState(ConnectionState newState) {
        this.currentState = newState;
        listener.onStateChanged(newState);
    }

    public ConnectionState getState() {
        return currentState;
    }

    public WifiP2pInfo getConnectionInfo() {
        return connectionInfo;
    }
}