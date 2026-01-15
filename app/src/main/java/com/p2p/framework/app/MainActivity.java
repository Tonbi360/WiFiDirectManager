package com.p2p.framework.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.p2p.framework.ConnectionState;
import com.p2p.framework.Peer;
import com.p2p.framework.WiFiDirectEvents;
import com.p2p.framework.WiFiDirectManager;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity implements WiFiDirectEvents {
    private static final String TAG = "P2P_App";

    private WiFiDirectManager p2pController;
    private TextView statusLabel;
    private TextView peersLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusLabel = findViewById(R.id.statusText);
        peersLabel = findViewById(R.id.peersText);
        Button btnDiscover = findViewById(R.id.btnDiscover);

        p2pController = new WiFiDirectManager(this, this);

        btnDiscover.setOnClickListener(v -> {
            Log.d(TAG, "Discovery button clicked!");
            if (hasPermissions()) {
                startP2PDiscovery();
            } else {
                requestRequiredPermissions();
            }
        });
    }

    private void startP2PDiscovery() {
        Log.d(TAG, "Calling p2pController.startDiscovery()");
        statusLabel.setText("Status: Starting Discovery...");
        p2pController.startDiscovery();
    }

    private boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED &&
                   checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestRequiredPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES);
        }
        requestPermissions(permissions.toArray(new String[0]), 100);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startP2PDiscovery();
            } else {
                Toast.makeText(this, "Permissions required", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        p2pController.register();
    }

    @Override
    protected void onPause() {
        super.onPause();
        p2pController.unregister();
    }

    @Override
    public void onPeerFound(Peer peer) {
        Log.d(TAG, "Peer discovered: " + peer.deviceName);
        peersLabel.setText("Found: " + peer.deviceName + "\nTap here to Connect");
        peersLabel.setOnClickListener(v -> {
            statusLabel.setText("Status: Connecting...");
            p2pController.connect(peer);
        });
    }

    @Override
    public void onPeerLost(Peer peer) {
        peersLabel.setText("Peers found:\n");
    }

    @Override
    public void onConnectionEstablished() {
        Log.d(TAG, "Connection established in Activity");
        Toast.makeText(this, "CONNECTED! Tap Status to send message.", Toast.LENGTH_LONG).show();
        
        // Setup the Send Trigger
        statusLabel.setText("Status: CONNECTED (Tap to Send)");
        statusLabel.setOnClickListener(v -> {
            String testMsg = "Hello from " + Build.MODEL;
            Log.d(TAG, "Sending: " + testMsg);
            p2pController.send(testMsg.getBytes());
        });
    }

    @Override
    public void onConnectionDropped() {
        statusLabel.setText("Status: DISCONNECTED");
        statusLabel.setOnClickListener(null);
        peersLabel.setText("Peers found:\n");
        Toast.makeText(this, "Connection Lost", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDataReceived(byte[] data) {
        String message = new String(data);
        Log.d(TAG, "Data Received: " + message);
        
        // Update the UI to show the message
        peersLabel.setText("RECEIVED: " + message);
        Toast.makeText(this, "New Message!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onError(String reason) {
        Log.e(TAG, "Error: " + reason);
        statusLabel.setText("Error: " + reason);
    }

    @Override
    public void onStateChanged(ConnectionState newState) {
        if (newState != ConnectionState.CONNECTED) {
            statusLabel.setText("Status: " + newState.name());
        }
    }
}