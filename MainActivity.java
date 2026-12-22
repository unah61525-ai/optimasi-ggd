package com.optimizer.layar;

import android.app.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.*;
import android.text.InputType;
import android.widget.*;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable revert = () -> run("wm size reset; wm density reset", "Resolusi/DPI dikembalikan");
    private LinearLayout root;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 96, 48, 48);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);
        root.setBackgroundColor(getPreferences(MODE_PRIVATE).getInt("bg", Color.rgb(18, 18, 18)));

        title("OPTIMIZER LAYAR");
        button("Pointer Maks + Pelicin", () -> run(
            "settings put system pointer_speed 7 && " + anim("0.5"), "Optimizer aktif"));
        button("Kembalikan normal", () -> run(
            "settings put system pointer_speed 0 && " + anim("1"), "Sudah normal"));

        title("CUSTOM RESOLUSI DPI");
        EditText w = input("Lebar (contoh 1080)");
        EditText h = input("Tinggi (contoh 2400)");
        EditText d = input("DPI (contoh 420)");
        button("Terapkan", () -> apply(w, h, d));
        button("Reset resolusi & DPI", revert);

        title("WARNA BACKGROUND");
        color("Hitam", Color.rgb(18, 18, 18));
        color("Biru", Color.rgb(13, 37, 63));
        color("Merah", Color.rgb(74, 14, 23));
        color("Hijau", Color.rgb(12, 54, 35));
        color("Ungu", Color.rgb(46, 20, 70));
        ready();
    }

    private String anim(String v) {
        return "settings put global window_animation_scale " + v
            + " && settings put global transition_animation_scale " + v
            + " && settings put global animator_duration_scale " + v;
    }

    private void apply(EditText w, EditText h, EditText d) {
        int x, y, dpi;
        try {
            x = Integer.parseInt(w.getText().toString());
            y = Integer.parseInt(h.getText().toString());
            dpi = Integer.parseInt(d.getText().toString());
        } catch (NumberFormatException e) { toast("Isi semua angka"); return; }
        if (x < 480 || x > 2160 || y < 800 || y > 3840 || dpi < 200 || dpi > 640) {
            toast("Batas: lebar 480-2160, tinggi 800-3840, DPI 200-640");
            return;
        }
        if (!run("wm size " + x + "x" + y + " && wm density " + dpi, "Diterapkan")) return;
        handler.removeCallbacks(revert);
        handler.postDelayed(revert, 15000);
        new AlertDialog.Builder(this)
            .setMessage("Simpan tampilan ini? Otomatis kembali dalam 15 detik.")
            .setPositiveButton("Simpan", (a, i) -> handler.removeCallbacks(revert))
            .setNegativeButton("Batal", (a, i) -> { handler.removeCallbacks(revert); revert.run(); })
            .setCancelable(false).show();
    }

    private boolean ready() {
        if (!Shizuku.pingBinder()) { toast("Jalankan aplikasi Shizuku dulu"); return false; }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(1);
            return false;
        }
        return true;
    }

    private boolean run(String cmd, String ok) {
        if (!ready()) return false;
        try {
            Method m = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
            m.setAccessible(true);
            Process p = (Process) m.invoke(null, new String[]{"sh", "-c", cmd}, null, null);
            boolean success = p.waitFor() == 0;
            toast(success ? ok : "Gagal: perintah ditolak HP ini");
            return success;
        } catch (Exception e) { toast("Error: " + e.getMessage()); return false; }
    }

    private void title(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(20);
        t.setTextColor(Color.WHITE);
        t.setPadding(0, 48, 0, 16);
        root.addView(t);
    }

    private void button(String s, Runnable r) {
        Button btn = new Button(this);
        btn.setText(s);
        btn.setOnClickListener(v -> r.run());
        root.addView(btn);
    }

    private EditText input(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.LTGRAY);
        root.addView(e);
        return e;
    }

    private void color(String name, int c) {
        button(name, () -> {
            root.setBackgroundColor(c);
            getPreferences(MODE_PRIVATE).edit().putInt("bg", c).apply();
        });
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
