package app.tisztabbnapok.dohany;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Kezdőképernyő-widget: Pötty, sorozat, mai állapot, +1 és Tiszta nap gomb. */
public class PottyWidget extends AppWidgetProvider {
    static final String PREFS = "tn_widget";
    static final String A_PLUS = "app.tisztabbnapok.dohany.WIDGET_PLUS";
    static final String A_CLEAN = "app.tisztabbnapok.dohany.WIDGET_CLEAN";

    static String day(int offset) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, offset);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    static JSONObject read(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            return new JSONObject(p.getString("data", "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    static void write(Context ctx, JSONObject d, String action) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = p.edit().putString("data", d.toString());
        if (action != null) {
            try {
                JSONArray arr = new JSONArray(p.getString("pending", "[]"));
                JSONObject it = new JSONObject();
                it.put("a", action);
                it.put("t", System.currentTimeMillis());
                arr.put(it);
                ed.putString("pending", arr.toString());
            } catch (Exception ignored) { }
        }
        ed.apply();
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(ctx));
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String a = intent.getAction();
        if (!A_PLUS.equals(a) && !A_CLEAN.equals(a)) return;
        try {
            JSONObject d = read(ctx);
            String today = day(0);
            boolean isToday = today.equals(d.optString("date"));
            int n = isToday ? d.optInt("n", 0) : 0;
            boolean clean = isToday && d.optBoolean("clean", false);
            int streak = d.optInt("streak", 0);
            if (!isToday && !day(-1).equals(d.optString("date"))) streak = 0;
            if (A_PLUS.equals(a)) {
                if (clean) streak = Math.max(0, streak - 1);
                n += 1;
                clean = false;
                d.put("date", today); d.put("n", n); d.put("clean", false); d.put("streak", streak);
                write(ctx, d, "plus1");
            } else {
                if (n > 0 || clean) { updateAll(ctx); return; }
                d.put("date", today); d.put("n", 0); d.put("clean", true); d.put("streak", streak + 1);
                write(ctx, d, "clean");
            }
        } catch (Exception ignored) { }
        updateAll(ctx);
    }

    static void updateAll(Context ctx) {
        AppWidgetManager m = AppWidgetManager.getInstance(ctx);
        int[] ids = m.getAppWidgetIds(new ComponentName(ctx, PottyWidget.class));
        for (int id : ids) m.updateAppWidget(id, build(ctx));
    }

    static PendingIntent broadcast(Context ctx, String action, int code) {
        Intent i = new Intent(ctx, PottyWidget.class);
        i.setAction(action);
        return PendingIntent.getBroadcast(ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static RemoteViews build(Context ctx) {
        JSONObject d = read(ctx);
        String today = day(0);
        String date = d.optString("date", "");
        boolean isToday = today.equals(date);
        int n = isToday ? d.optInt("n", 0) : 0;
        boolean clean = isToday && d.optBoolean("clean", false);
        int streak = (isToday || day(-1).equals(date)) ? d.optInt("streak", 0) : 0;
        String name = d.optString("name", "Csipi");
        String lvl = d.optString("lvl", "");

        String lang = d.optString("lang", "en");
        int li = "hu".equals(lang) ? 0 : "nl".equals(lang) ? 2 : "de".equals(lang) ? 3 : "es".equals(lang) ? 4 : "fr".equals(lang) ? 5 : "pl".equals(lang) ? 6 : 1;
        String[] tOpen = {"Nyisd meg egyszer az alkalmazást", "Open the app once", "Open de app één keer", "Öffne die App einmal", "Abre la app una vez", "Ouvre l’appli une fois", "Otwórz aplikację raz"};
        String[] tClean = {"Ma tiszta nap 🌱", "Clean day today 🌱", "Vandaag een schone dag 🌱", "Heute freier Tag 🌱", "Hoy, día limpio 🌱", "Jour sans aujourd’hui 🌱", "Dziś czysty dzień 🌱"};
        String[] tToday = {"Ma: ", "Today: ", "Vandaag: ", "Heute: ", "Hoy: ", "Aujourd’hui : ", "Dziś: "};
        String[] tNone = {"Ma még nincs beírva", "Nothing logged today", "Vandaag nog niets ingevuld", "Heute noch nichts eingetragen", "Hoy aún no hay nada", "Rien de noté aujourd’hui", "Dziś brak wpisu"};
        String[] tDays = {" nap", " days", " dagen", " Tage", " días", " jours", " dni"};
        String[] tBtn = {"🌱 Tiszta", "🌱 Clean", "🌱 Schoon", "🌱 Frei", "🌱 Limpio", "🌱 Sans", "🌱 Czysty"};
        String status;
        if (date.isEmpty()) status = tOpen[li];
        else if (clean) status = tClean[li];
        else if (n > 0) status = tToday[li] + n + (li == 0 ? " alkalom" : "×");
        else status = tNone[li];

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_potty);
        rv.setTextViewText(R.id.wStreak, "🔥 " + streak + tDays[li]);
        rv.setTextViewText(R.id.wClean, tBtn[li]);
        rv.setTextViewText(R.id.wStatus, status);
        rv.setTextViewText(R.id.wName, lvl.isEmpty() ? name : lvl);
        rv.setViewVisibility(R.id.wClean, (n > 0 || clean) ? View.GONE : View.VISIBLE);

        Intent open = new Intent(ctx, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent po = PendingIntent.getActivity(ctx, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.wTop, po);
        rv.setOnClickPendingIntent(R.id.wPlus, broadcast(ctx, A_PLUS, 1));
        rv.setOnClickPendingIntent(R.id.wClean, broadcast(ctx, A_CLEAN, 2));
        return rv;
    }
}
