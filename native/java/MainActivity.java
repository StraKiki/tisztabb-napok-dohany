package app.tisztabbnapok.dohany;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    /** Az ikon hosszú lenyomásával indított gyorsművelet (sos / plus / clean), amíg a webes rész át nem veszi. */
    static volatile String pendingShortcut = null;
    private int tries = 0;

    static synchronized String take() {
        String s = pendingShortcut;
        pendingShortcut = null;
        return s;
    }

    private void grab(Intent i) {
        if (i == null) return;
        String s = i.getStringExtra("cd_sc");
        if (s == null) return;
        i.removeExtra("cd_sc");
        pendingShortcut = s;
        tries = 0;
        deliver(600);
    }

    /** Átadja a műveletet a webes résznek; ha az még nem töltődött be, újrapróbálja. */
    private void deliver(long delay) {
        if (bridge == null) return;
        final WebView w = bridge.getWebView();
        if (w == null) return;
        w.postDelayed(() -> {
            final String s = pendingShortcut;
            if (s == null) return;
            w.evaluateJavascript("(function(){try{return !!(window.cdRun&&window.cdRun('" + s + "'))}catch(e){return false}})()", r -> {
                if ("true".equals(r)) {
                    if (s.equals(pendingShortcut)) pendingShortcut = null;
                } else if (++tries < 40) {
                    deliver(350);
                }
            });
        }, delay);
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
        setIntent(intent);
        grab(intent);
    }
}
