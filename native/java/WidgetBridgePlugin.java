package app.tisztabbnapok.dohany;

import android.content.Context;
import android.content.SharedPreferences;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Híd az alkalmazás és a kezdőképernyő-widget között. */
@CapacitorPlugin(name = "WidgetBridge")
public class WidgetBridgePlugin extends Plugin {

    @PluginMethod
    public void update(PluginCall call) {
        String data = call.getString("data", "{}");
        SharedPreferences p = getContext().getSharedPreferences(PottyWidget.PREFS, Context.MODE_PRIVATE);
        p.edit().putString("data", data).apply();
        PottyWidget.updateAll(getContext());
        call.resolve();
    }

    @PluginMethod
    public void takePending(PluginCall call) {
        SharedPreferences p = getContext().getSharedPreferences(PottyWidget.PREFS, Context.MODE_PRIVATE);
        String s = p.getString("pending", "[]");
        p.edit().putString("pending", "[]").apply();
        JSObject r = new JSObject();
        r.put("items", s);
        call.resolve(r);
    }
    @PluginMethod
    public void takeShortcut(PluginCall call) {
        JSObject r = new JSObject();
        r.put("a", MainActivity.take());
        call.resolve(r);
    }
    @PluginMethod
    public void requestReview(PluginCall call) {
        try {
            com.google.android.play.core.review.ReviewManager m = com.google.android.play.core.review.ReviewManagerFactory.create(getContext());
            m.requestReviewFlow().addOnCompleteListener(t -> {
                if (t.isSuccessful() && getActivity() != null) {
                    m.launchReviewFlow(getActivity(), t.getResult()).addOnCompleteListener(f -> { JSObject r = new JSObject(); r.put("ok", true); call.resolve(r); });
                } else { JSObject r = new JSObject(); r.put("ok", false); call.resolve(r); }
            });
        } catch (Exception e) { JSObject r = new JSObject(); r.put("ok", false); call.resolve(r); }
    }
}
