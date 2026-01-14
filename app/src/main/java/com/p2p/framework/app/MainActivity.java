package com.p2p.framework.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.p2p.framework.ConnectionState;
import com.p2p.framework.Peer;
import com.p2p.framework.WiFiDirectEvents;
import com.p2p.framework.WiFiDirectManager;

public class MainActivity extends Activity implements WiFiDirectEvents {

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

        // Initialize the Manager
        p2pController = new WiFiDirectManager(this, this);

        btnDiscover.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            } else {
                p2pController.startDiscovery();
            }
        });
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

    // --- WiFiDirectEvents Implementation ---

    @Override
    public void onPeerFound(Peer peer) {
        peersLabel.append("\n" + peer.deviceName + " [" + peer.deviceAddress + "]");
    }

    @Override
    public void onPeerLost(Peer peer) {
        // Handle peer removal logic later
    }

    @Override
    public void onConnectionEstablished() {
        Toast.makeText(this, "Connected!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onConnectionDropped() {
        Toast.makeText(this, "Disconnected", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDataReceived(byte[] data) {
        // For now, do nothing
    }

    @Override
    public void onError(String reason) {
        statusLabel.setText("Error: " + reason);
    }

    @Override
    public void onStateChanged(ConnectionState newState) {
        statusLabel.setText("Status: " + newState.name());
    }
}