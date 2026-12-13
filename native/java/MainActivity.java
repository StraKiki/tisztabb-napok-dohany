package app.tisztabbnapok.dohany;

import android.content.Intent;
import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    /** Az ikon hosszú lenyomásával indított gyorsművelet (sos / plus / clean), amíg a webes rész át nem veszi. */
    static volatile String pendingShortcut = null;

    static void grab(Intent i) {
        if (i == null) return;
        String s = i.getStringExtra("cd_sc");
        if (s != null) pendingShortcut = s;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(WidgetBridgePlugin.class);
        super.onCreate(savedInstanceState);
        grab(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        grab(intent);
        try {
            if (bridge != null && bridge.getWebView() != null) {
                bridge.getWebView().post(() -> bridge.getWebView().evaluateJavascript("window.cdShortcut&&window.cdShortcut()", null));
            }
        } catch (Exception e) {
            // a webes rész induláskor amúgy is lekérdezi
        }
    }
}
