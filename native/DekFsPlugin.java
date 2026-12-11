package it.example.deck;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.util.Base64;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.File;
import java.io.RandomAccessFile;
import java.util.Locale;

@CapacitorPlugin(name = "DekFs")
public class DekFsPlugin extends Plugin {

    @PluginMethod
    public void hasAccess(PluginCall call) {
        boolean ok = Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager();
        JSObject r = new JSObject();
        r.put("access", ok);
        call.resolve(r);
    }

    @PluginMethod
    public void requestAccess(PluginCall call) {
        try {
            Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + getContext().getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
        } catch (Exception e) {
            Intent i = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
        }
        call.resolve();
    }

    private static boolean isAudio(String n) {
        String s = n.toLowerCase(Locale.ROOT);
        return s.endsWith(".mp3") || s.endsWith(".wav") || s.endsWith(".flac") || s.endsWith(".m4a")
                || s.endsWith(".aac") || s.endsWith(".ogg") || s.endsWith(".oga") || s.endsWith(".opus")
                || s.endsWith(".aif") || s.endsWith(".aiff") || s.endsWith(".wma");
    }

    @PluginMethod
    public void list(PluginCall call) {
        String path = call.getString("path");
        if (path == null) { call.reject("path"); return; }
        File[] fs = new File(path).listFiles();
        JSArray items = new JSArray();
        if (fs != null) {
            for (File f : fs) {
                String n = f.getName();
                if (n.startsWith(".")) continue;
                boolean dir = f.isDirectory();
                if (!dir && !isAudio(n)) continue;
                JSObject o = new JSObject();
                o.put("name", n);
                o.put("path", f.getAbsolutePath());
                o.put("dir", dir);
                o.put("size", dir ? 0 : f.length());
                items.put(o);
            }
        }
        JSObject r = new JSObject();
        r.put("items", items);
        call.resolve(r);
    }

    @PluginMethod
    public void readRange(PluginCall call) {
        String path = call.getString("path");
        Double off = call.getDouble("offset", 0.0);
        Integer len = call.getInt("length", 0);
        if (path == null || len == null || len <= 0) { call.reject("args"); return; }
        try (RandomAccessFile raf = new RandomAccessFile(path, "r")) {
            raf.seek(off.longValue());
            byte[] buf = new byte[len];
            int total = 0;
            while (total < len) {
                int n = raf.read(buf, total, len - total);
                if (n < 0) break;
                total += n;
            }
            byte[] out = total == len ? buf : java.util.Arrays.copyOf(buf, total);
            JSObject r = new JSObject();
            r.put("data", Base64.encodeToString(out, Base64.NO_WRAP));
            call.resolve(r);
        } catch (Exception e) {
            call.reject(e.getMessage());
        }
    }
}
