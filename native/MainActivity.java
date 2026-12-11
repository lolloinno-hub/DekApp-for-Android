package it.example.deck;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(DekFsPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
