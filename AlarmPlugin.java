package com.hisab.personal;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "Alarm")
public class AlarmPlugin extends Plugin {

    @PluginMethod
    public void set(PluginCall call) {
        JSArray items = call.getArray("items");
        Context c = getContext();
        c.getSharedPreferences(AlarmStore.PREF, Context.MODE_PRIVATE).edit()
                .putString("items", items == null ? "[]" : items.toString()).apply();
        AlarmStore.schedule(c);
        call.resolve();
    }

    @PluginMethod
    public void test(PluginCall call) {
        AlarmStore.testIn(getContext(), 30000);
        call.resolve();
    }

    @PluginMethod
    public void fullOk(PluginCall call) {
        boolean ok = true;
        if (Build.VERSION.SDK_INT >= 34) {
            NotificationManager nm = (NotificationManager) getContext().getSystemService(Context.NOTIFICATION_SERVICE);
            ok = nm.canUseFullScreenIntent();
        }
        JSObject r = new JSObject();
        r.put("ok", ok);
        call.resolve(r);
    }

    @PluginMethod
    public void fullAsk(PluginCall call) {
        if (Build.VERSION.SDK_INT >= 34) {
            Intent i = new Intent("android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT",
                    Uri.parse("package:" + getContext().getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                getContext().startActivity(i);
            } catch (Exception e) {
            }
        }
        call.resolve();
    }
}
