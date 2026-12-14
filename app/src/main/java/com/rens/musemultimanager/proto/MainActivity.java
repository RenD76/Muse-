package com.rens.musemultimanager.proto;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * MUSE MULTI MANAGER v0.2 — fitur Space 03 di APK.
 * Login akun hanya di halaman resmi Muse dalam slot WebView terisolasi.
 * Aplikasi tidak menyimpan password/OTP akun Muse.
 * Broadcast, chat, skill, dan proxy adalah data lokal di HP ini.
 */
public class MainActivity extends Activity {
    private static final int BG = Color.rgb(11, 16, 32);
    private static final int CARD = Color.rgb(27, 31, 58);
    private static final int CARD2 = Color.rgb(20, 42, 54);
    private static final int TEXT = Color.rgb(238, 240, 255);
    private static final int MUTED = Color.rgb(170, 180, 205);
    private static final int ACCENT = Color.rgb(45, 212, 191);
    private static final int PURPLE = Color.rgb(139, 92, 246);
    private static final int RED = Color.rgb(220, 38, 38);
    // Verifikasi lokal demo untuk ganti Manager (sama seperti Space).
    private static final String MANAGER_PASSWORD = "123";

    private Store store;
    private FrameLayout content;
    private String page = "akun";
    private final List<Button> navButtons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.rgb(16, 20, 42));
        nav.setPadding(dp(4), dp(4), dp(4), dp(6));
        String[][] tabs = {{"akun", "Akun"}, {"monitor", "Monitor"},
                {"sessions", "Sessions"}, {"settings", "Settings"}};
        for (String[] t : tabs) {
            final String key = t[0];
            Button b = new Button(this);
            b.setText(t[1]); b.setTextSize(12); b.setAllCaps(false);
            b.setOnClickListener(v -> { page = key; render(); });
            navButtons.add(b);
            nav.addView(b, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        root.addView(nav);
        setContentView(root);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (store != null) render(); }

    @Override
    public void onBackPressed() {
        if (!page.equals("akun") && !page.equals("monitor")
                && !page.equals("sessions") && !page.equals("settings")) {
            page = "settings"; render();
        } else super.onBackPressed();
    }

    private void render() {
        String[] tabs = {"akun", "monitor", "sessions", "settings"};
        for (int i = 0; i < navButtons.size(); i++) {
            boolean active = tabs[i].equals(page);
            navButtons.get(i).setTextColor(active ? ACCENT : MUTED);
            navButtons.get(i).setBackgroundColor(active ? CARD : Color.TRANSPARENT);
        }
        ScrollView scroll = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(14), dp(14), dp(14), dp(24));
        scroll.addView(col);
        content.removeAllViews();
        content.addView(scroll);
        if (page.equals("akun")) screenAkun(col);
        else if (page.equals("monitor")) screenMonitor(col);
        else if (page.equals("sessions")) screenSessions(col);
        else if (page.equals("settings")) screenSettings(col);
        else if (page.equals("broadcast")) screenBroadcast(col);
        else if (page.equals("skilllist")) screenSkillList(col);
        else if (page.equals("skilltransfer")) screenSkillTransfer(col);
        else if (page.equals("members")) screenMembers(col);
        else if (page.equals("ecosystem")) screenEcosystem(col);
        else if (page.startsWith("chat:")) screenChat(col, page.substring(5));
        else screenAkun(col);
    }

    private TextView header(LinearLayout col, String text) {
        TextView t = tv(text, 19, TEXT, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(4), 0, dp(12));
        col.addView(t);
        return t;
    }

    private TextView section(LinearLayout col, String text) {
        TextView t = tv(text, 13, ACCENT, true);
        t.setPadding(0, dp(14), 0, dp(6));
        col.addView(t);
        return t;
    }

    private LinearLayout card(LinearLayout col) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD); bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), Color.rgb(58, 64, 110));
        c.setBackground(bg);
        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        col.addView(c, lp);
        return c;
    }

    private TextView tv(String text, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button btn(String text, int bgColor) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(13); b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor); bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(8); lp.topMargin = dp(6);
        b.setLayoutParams(lp);
        return b;
    }

    private Button wideBtn(String text, int bgColor) {
        Button b = btn(text, bgColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6); lp.bottomMargin = dp(4);
        b.setLayoutParams(lp);
        return b;
    }

    private EditText input(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint); e.setText(value == null ? "" : value);
        e.setTextColor(TEXT); e.setHintTextColor(MUTED); e.setTextSize(14);
        e.setBackgroundColor(CARD2);
        e.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6);
        e.setLayoutParams(lp);
        return e;
    }

    private Spinner spinner(List<String> items) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, items);
        s.setAdapter(ad);
        s.setBackgroundColor(CARD2);
        return s;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private void backBtn(LinearLayout col) {
        Button b = btn("← Kembali", CARD2);
        b.setOnClickListener(v -> { page = "settings"; render(); });
        col.addView(b);
    }

    private void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private void put(JSONObject o, String k, Object v) {
        try { o.put(k, v); } catch (JSONException ignored) { }
    }
    private String now() {
        return new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());
    }

    // ---------- Beranda / Akun ----------
    private void screenAkun(LinearLayout col) {
        header(col, "MUSE MULTI MANAGER");
        col.addView(tv("Login tiap akun di halaman resmi Muse lewat slot WebView terisolasi. "
                + "Fitur lain di aplikasi ini adalah data lokal.", 12, MUTED, false));
        section(col, "AKUN");
        JSONArray accounts = store.accounts();
        if (accounts.length() == 0) {
            LinearLayout empty = card(col);
            empty.addView(tv("Belum ada akun", 17, TEXT, true));
            empty.addView(tv("Tekan + Tambah Akun untuk menambahkan akun pertamamu. "
                    + "Akun pertama otomatis menjadi Manager Utama, lalu slot "
                    + "login resminya langsung dibuka.", 13, MUTED, false));
        }
        for (int i = 0; i < accounts.length(); i++) {
            final JSONObject a = accounts.optJSONObject(i);
            if (a == null) continue;
            LinearLayout c = card(col);
            boolean isManager = a.optInt("id") == store.managerId();
            String flag = a.optString("flag");
            c.addView(tv(a.optString("name") + (flag.isEmpty() ? "" : " " + flag), 17, TEXT, true));
            c.addView(tv((isManager ? "Manager Utama" : "Member") + " • "
                    + a.optString("status", "Aktif") + " • Slot " + store.slotOf(a),
                    12, ACCENT, false));
            if (!a.optString("email").isEmpty())
                c.addView(tv(a.optString("email"), 12, MUTED, false));
            JSONObject proxy = a.optJSONObject("proxy");
            String country = proxy == null ? "" : proxy.optString("country");
            c.addView(tv(country.isEmpty() ? "Proxy: belum diatur"
                    : "Proxy " + country + (flag.isEmpty() ? "" : " " + flag), 12, MUTED, false));
            c.addView(tv("Division: " + a.optString("division", "-")
                    + " • Inbox: " + a.optJSONArray("inbox").length()
                    + " • Skill dipelajari: " + a.optJSONArray("learned").length(), 12, MUTED, false));
            LinearLayout r = row();
            Button open = btn("Buka Slot", PURPLE);
            open.setOnClickListener(v -> openSlot(a));
            r.addView(open);
            Button del = btn("Hapus", RED);
            del.setOnClickListener(v -> confirmDelete(a));
            r.addView(del);
            c.addView(r);
        }
        Button add = wideBtn("+ Tambah Akun", CARD2);
        add.setOnClickListener(v -> dialogTambahAkun());
        col.addView(add);
        Button bc = wideBtn(accounts.length() == 0
                ? "Broadcast (belum ada akun)" : "Broadcast", PURPLE);
        bc.setOnClickListener(v -> {
            if (store.accounts().length() == 0) {
                toast("Belum ada akun — tambahkan akun dulu untuk Broadcast");
                return;
            }
            page = "broadcast"; render();
        });
        col.addView(bc);
    }

    private void openSlot(JSONObject a) {
        int slot = store.slotOf(a);
        if (slot < 1 || slot > Store.MAX_SLOTS) {
            toast("Semua " + Store.MAX_SLOTS + " slot terpakai. "
                    + "Hapus akun lain dulu agar akun ini dapat slot sendiri.");
            return;
        }
        Class<?>[] slots = {
                Slot1Activity.class, Slot2Activity.class, Slot3Activity.class,
                Slot4Activity.class, Slot5Activity.class, Slot6Activity.class,
                Slot7Activity.class, Slot8Activity.class, Slot9Activity.class,
                Slot10Activity.class, Slot11Activity.class, Slot12Activity.class
        };
        Intent intent = new Intent(this, slots[slot - 1]);
        intent.putExtra("accountName", a.optString("name"));
        intent.putExtra("slotIndex", slot);
        // Slot bekas akun lain dibersihkan di SlotActivity sebelum load pertama.
        intent.putExtra("needsReset", a.optBoolean("needsReset", false));
        startActivity(intent);
        if (a.optBoolean("needsReset", false)) store.clearNeedsReset(a.optInt("id"));
    }

    private void confirmDelete(final JSONObject a) {
        if (a.optInt("id") == store.managerId() && store.accounts().length() > 1) {
            new AlertDialog.Builder(this)
                    .setTitle("Manager tidak bisa dihapus")
                    .setMessage(a.optString("name") + " sedang menjadi Manager. "
                            + "Ganti Manager dulu di Settings, baru akun ini bisa dihapus.")
                    .setPositiveButton("Mengerti", null).show();
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(20), dp(24), dp(8));
        TextView warn = tv("⚠", 44, RED, true);
        warn.setGravity(Gravity.CENTER);
        box.addView(warn);
        TextView title = tv("Hapus akun ini?", 22, TEXT, true);
        title.setGravity(Gravity.CENTER);
        box.addView(title);
        TextView msg = tv(a.optString("name")
                + (a.optString("email").isEmpty() ? "" : "\n" + a.optString("email"))
                + "\n\nAkun akan hilang dari beranda, Members, Broadcast, Skill Transfer, "
                + "UBAH PROXY AKUN, dan division-nya. Tidak bisa dikembalikan.",
                15, MUTED, false);
        msg.setGravity(Gravity.CENTER);
        box.addView(msg);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        LinearLayout buttons = row();
        Button cancel = btn("Batal", CARD2);
        cancel.setTextSize(16);
        cancel.setOnClickListener(v -> dialog.dismiss());
        Button yes = btn("Ya, Hapus", RED);
        yes.setTextSize(16);
        yes.setOnClickListener(v -> {
            store.deleteAccount(a.optInt("id"));
            dialog.dismiss();
            toast(a.optString("name") + " dihapus");
            render();
        });
        buttons.addView(cancel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        buttons.addView(yes, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(buttons);
        dialog.show();
    }

    private void dialogTambahAkun() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));
        final EditText name = input("Nama akun", "");
        final EditText email = input("Email (label lokal, bukan login)", "");
        email.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        box.addView(name); box.addView(email);
        box.addView(tv((store.accounts().length() == 0
                        ? "Akun pertama ini otomatis menjadi Manager Utama. "
                        : "Akun baru jadi Member di division Kantor. ")
                + "Akun mendapat slot "
                + "WebView terisolasi sendiri (maksimal " + Store.MAX_SLOTS + " akun). "
                + "Setelah ditambah, slot barunya langsung dibuka dan tampil halaman "
                + "login resmi Muse yang baru. Jangan masukkan password di sini.",
                12, MUTED, false));
        new AlertDialog.Builder(this)
                .setTitle("Tambah Akun").setView(box)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Tambah", (d, w) -> {
                    String n = name.getText().toString().trim();
                    String e = email.getText().toString().trim();
                    if (n.isEmpty()) { toast("Nama wajib diisi"); return; }
                    if (!e.isEmpty() && !e.contains("@")) { toast("Format email tidak valid"); return; }
                    JSONArray arr = store.accounts();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject x = arr.optJSONObject(i);
                        if (x != null && !e.isEmpty()
                                && e.equalsIgnoreCase(x.optString("email"))) {
                            toast("Email sudah dipakai akun lain"); return;
                        }
                    }
                    JSONObject created = store.addAccount(n, e);
                    if (created == null) {
                        new AlertDialog.Builder(this)
                                .setTitle("Slot penuh")
                                .setMessage("Semua " + Store.MAX_SLOTS + " slot akun "
                                        + "sudah terpakai. Hapus akun yang tidak dipakai "
                                        + "dulu, baru tambah akun baru.")
                                .setPositiveButton("Mengerti", null).show();
                        return;
                    }
                    toast(n + " ditambahkan — membuka slot login barunya");
                    render();
                    // Langsung buka slot bersih milik akun baru: halaman login
                    // resmi baru, bukan sesi akun lain.
                    openSlot(created);
                }).show();
    }

    // ---------- Broadcast ----------
    private void screenBroadcast(LinearLayout col) {
        backBtn(col);
        header(col, "Broadcast");
        col.addView(tv("Kirim pesan/perintah ke inbox lokal beberapa akun sekaligus.",
                12, MUTED, false));
        section(col, "TUJUAN");
        if (store.accounts().length() == 0)
            col.addView(tv("Belum ada akun. Tambahkan akun dulu di beranda "
                    + "untuk memakai Broadcast.", 14, MUTED, false));
        final List<CheckBox> checks = new ArrayList<>();
        final List<JSONObject> targets = new ArrayList<>();
        JSONArray accounts = store.accounts();
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject a = accounts.optJSONObject(i);
            if (a == null) continue;
            CheckBox cb = new CheckBox(this);
            cb.setText(a.optString("name") + " (Proxy "
                    + a.optJSONObject("proxy").optString("country", "-") + ")");
            cb.setTextColor(TEXT); cb.setChecked(true);
            checks.add(cb); targets.add(a);
            col.addView(cb);
        }
        final EditText message = input("Isi pesan / perintah broadcast", "");
        col.addView(message);
        final TextView status = tv("", 13, ACCENT, false);
        Button send = wideBtn("Kirim Broadcast", PURPLE);
        send.setEnabled(store.accounts().length() > 0);
        send.setOnClickListener(v -> {
            String text = message.getText().toString().trim();
            if (text.isEmpty()) { toast("Isi pesan dulu"); return; }
            StringBuilder sb = new StringBuilder();
            int sent = 0;
            for (int i = 0; i < checks.size(); i++) {
                if (!checks.get(i).isChecked()) continue;
                JSONObject a = targets.get(i);
                JSONObject item = new JSONObject();
                put(item, "text", text); put(item, "time", now()); put(item, "from", "Broadcast");
                a.optJSONArray("inbox").put(item);
                sb.append("✓ Terkirim ke ").append(a.optString("name")).append("\n");
                sent++;
            }
            store.save();
            status.setText(sent == 0 ? "Tidak ada akun tujuan dipilih." : sb.toString().trim());
            if (sent > 0) message.setText("");
        });
        col.addView(send);
        Button wake = wideBtn("Wake All", CARD2);
        wake.setEnabled(store.accounts().length() > 0);
        wake.setOnClickListener(v -> {
            JSONArray arr = store.accounts();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject a = arr.optJSONObject(i);
                if (a == null) continue;
                put(a, "status", "Aktif");
                JSONObject item = new JSONObject();
                put(item, "text", "Wake All — slot dibangunkan");
                put(item, "time", now()); put(item, "from", "Sistem");
                a.optJSONArray("inbox").put(item);
            }
            store.save();
            status.setText("✓ Wake All terkirim ke semua akun.");
        });
        col.addView(wake);
        col.addView(status);
        section(col, "INBOX TERAKHIR PER AKUN");
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject a = accounts.optJSONObject(i);
            if (a == null) continue;
            JSONArray inbox = a.optJSONArray("inbox");
            String last = inbox.length() == 0 ? "(kosong)"
                    : inbox.optJSONObject(inbox.length() - 1).optString("text");
            col.addView(tv(a.optString("name") + ": " + last, 12, MUTED, false));
        }
    }

    // ---------- Monitor & Sessions ----------
    private void screenMonitor(LinearLayout col) {
        header(col, "Monitor");
        JSONArray accounts = store.accounts();
        if (accounts.length() == 0)
            col.addView(tv("Belum ada akun untuk dimonitor.", 14, MUTED, false));
        for (int i = 0; i < accounts.length(); i++) {
            final JSONObject a = accounts.optJSONObject(i);
            if (a == null) continue;
            LinearLayout c = card(col);
            c.addView(tv(a.optString("name") + (a.optInt("id") == store.managerId()
                    ? " — Manager Utama" : " — Member"), 16, TEXT, true));
            c.addView(tv("Status lokal: " + a.optString("status", "Aktif")
                    + " • Slot " + store.slotOf(a), 12, MUTED, false));
            c.addView(tv("Proxy " + a.optJSONObject("proxy").optString("country", "-")
                    + " • Division " + a.optString("division", "-"), 12, MUTED, false));
            c.addView(tv("Inbox: " + a.optJSONArray("inbox").length()
                    + " • Skill dipelajari: " + a.optJSONArray("learned").length(), 12, MUTED, false));
            Button open = btn("Buka Slot", PURPLE);
            open.setOnClickListener(v -> openSlot(a));
            c.addView(open);
        }
        col.addView(tv("Status di sini adalah status lokal aplikasi, bukan status login "
                + "akun Muse yang sebenarnya.", 12, MUTED, false));
    }

    private void screenSessions(LinearLayout col) {
        header(col, "Sessions");
        LinearLayout c = card(col);
        LinearLayout r = row();
        TextView label = tv("Mode jaga slot tetap hidup", 15, TEXT, true);
        r.addView(label, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final Switch sw = new Switch(this);
        sw.setChecked(store.data.optBoolean("keepSlot", false));
        sw.setOnCheckedChangeListener((button, checked) -> {
            put(store.data, "keepSlot", checked);
            store.save();
            toast(checked ? "Mode jaga slot aktif (lokal)" : "Mode jaga slot mati");
        });
        r.addView(sw);
        c.addView(r);
        c.addView(tv("Penanda lokal agar slot diingat tetap dijaga. Sesi login tiap slot "
                + "tersimpan terpisah di direktori WebView masing-masing.", 12, MUTED, false));
        section(col, "SLOT");
        JSONArray accounts = store.accounts();
        if (accounts.length() == 0)
            col.addView(tv("Belum ada slot akun. Tambahkan akun di beranda.", 14, MUTED, false));
        for (int i = 0; i < accounts.length(); i++) {
            final JSONObject a = accounts.optJSONObject(i);
            if (a == null) continue;
            LinearLayout card = card(col);
            card.addView(tv(a.optString("name") + " — Slot " + store.slotOf(a), 15, TEXT, true));
            card.addView(tv("Cookie/storage terisolasi per slot. Reset dilakukan dari "
                    + "dalam slot (tombol Reset Slot).", 12, MUTED, false));
            Button open = btn("Buka Slot", PURPLE);
            open.setOnClickListener(v -> openSlot(a));
            card.addView(open);
        }
    }

    // ---------- Settings ----------
    private void screenSettings(LinearLayout col) {
        header(col, "MUSE MULTI MANAGER");
        // Slot Manager paling atas.
        LinearLayout mgr = card(col);
        LinearLayout r = row();
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        JSONObject manager = store.manager();
        if (manager == null) {
            left.addView(tv("Belum ada Manager — tambahkan akun pertama", 15, TEXT, true));
            left.addView(tv("Manager", 12, ACCENT, false));
        } else {
            left.addView(tv(manager.optString("name"), 17, TEXT, true));
            left.addView(tv("Manager", 12, ACCENT, false));
        }
        r.addView(left, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (store.accounts().length() >= 2) {
            Button change = btn("Ganti Manager", PURPLE);
            change.setOnClickListener(v -> dialogGantiManager());
            r.addView(change);
        }
        mgr.addView(r);

        section(col, "CHAT ROOMS");
        menuItem(col, "Muse Talk", () -> { page = "chat:Muse Talk"; render(); });
        JSONArray divs = store.divisions();
        for (int i = 0; i < divs.length(); i++) {
            JSONObject d = divs.optJSONObject(i);
            if (d == null) continue;
            final String name = d.optString("name");
            menuItem(col, "# " + name, () -> { page = "chat:" + name; render(); });
        }
        menuItem(col, "+ Tambah Division", this::dialogTambahDivision);
        menuItem(col, "Skill Transfer", () -> { page = "skilltransfer"; render(); });

        section(col, "TOOLS & PAGES");
        menuItem(col, "Broadcast", () -> { page = "broadcast"; render(); });
        menuItem(col, "Skill List (" + store.skills().length() + ")",
                () -> { page = "skilllist"; render(); });
        menuItem(col, "Members (" + store.accounts().length() + ")",
                () -> { page = "members"; render(); });
        menuItem(col, "Ecosystem / Activity Statistics",
                () -> { page = "ecosystem"; render(); });

        section(col, "SERVER");
        LinearLayout server = card(col);
        server.addView(tv("Change Server — Fnatyx", 14, TEXT, true));
        server.addView(tv("Pilihan server lokal/demo di aplikasi ini.", 12, MUTED, false));

        // Proxy per akun, tersembunyi default.
        final LinearLayout proxyBox = new LinearLayout(this);
        proxyBox.setOrientation(LinearLayout.VERTICAL);
        proxyBox.setVisibility(View.GONE);
        Button toggle = wideBtn("UBAH PROXY AKUN ▼", CARD2);
        toggle.setOnClickListener(v -> {
            boolean show = proxyBox.getVisibility() == View.GONE;
            proxyBox.setVisibility(show ? View.VISIBLE : View.GONE);
            toggle.setText(show ? "UBAH PROXY AKUN ▲" : "UBAH PROXY AKUN ▼");
        });
        col.addView(toggle);
        col.addView(proxyBox);
        proxyBox.addView(tv("Proxy tersimpan lokal per akun. Penerapan routing proxy "
                + "ke WebView menyusul — belum aktif, jadi IP slot belum berubah.",
                12, Color.rgb(251, 191, 36), false));
        JSONArray accounts = store.accounts();
        if (accounts.length() == 0)
            proxyBox.addView(tv("Belum ada akun untuk diatur proxy-nya.", 13, MUTED, false));
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject a = accounts.optJSONObject(i);
            if (a != null) proxyForm(proxyBox, a);
        }
    }

    private void menuItem(LinearLayout col, String text, Runnable action) {
        Button b = wideBtn(text, CARD);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setOnClickListener(v -> action.run());
        col.addView(b);
    }

    private void dialogGantiManager() {
        final EditText pass = input("Password verifikasi", "");
        pass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));
        box.addView(pass);
        new AlertDialog.Builder(this)
                .setTitle("Verifikasi Ganti Manager").setView(box)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Verifikasi", (d, w) -> {
                    if (!MANAGER_PASSWORD.equals(pass.getText().toString())) {
                        toast("Password salah");
                        return;
                    }
                    List<JSONObject> members = new ArrayList<>();
                    List<String> names = new ArrayList<>();
                    JSONArray arr = store.accounts();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject a = arr.optJSONObject(i);
                        if (a != null && a.optInt("id") != store.managerId()) {
                            members.add(a); names.add(a.optString("name"));
                        }
                    }
                    if (members.isEmpty()) { toast("Tidak ada member lain"); return; }
                    new AlertDialog.Builder(this)
                            .setTitle("Pilih Manager baru")
                            .setItems(names.toArray(new String[0]), (d2, which) -> {
                                JSONObject chosen = members.get(which);
                                store.setManager(chosen.optInt("id"));
                                toast(chosen.optString("name") + " sekarang Manager Utama");
                                render();
                            })
                            .setNegativeButton("Batal", null).show();
                }).show();
    }

    private void proxyForm(LinearLayout parent, final JSONObject a) {
        LinearLayout c = card(parent);
        final JSONObject proxy = a.optJSONObject("proxy");
        c.addView(tv(a.optString("name") + " — Proxy "
                + proxy.optString("country", "-"), 15, TEXT, true));
        final Spinner type = spinner(java.util.Arrays.asList("HTTP", "SOCKS5"));
        type.setSelection("SOCKS5".equals(proxy.optString("type")) ? 1 : 0);
        c.addView(tv("Tipe", 12, MUTED, false)); c.addView(type);
        List<String> countries = java.util.Arrays.asList(Store.COUNTRIES);
        final Spinner country = spinner(countries);
        int idx = countries.indexOf(proxy.optString("country"));
        if (idx >= 0) country.setSelection(idx);
        c.addView(tv("Negara", 12, MUTED, false)); c.addView(country);
        final EditText host = input("Host proxy", proxy.optString("host"));
        final EditText port = input("Port", proxy.optString("port"));
        port.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText user = input("Username", proxy.optString("user"));
        final EditText pass = input("Password proxy", proxy.optString("pass"));
        pass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        final EditText quick = input("Quick paste host:port:username:password", "");
        c.addView(host); c.addView(port); c.addView(user); c.addView(pass); c.addView(quick);
        final TextView result = tv("", 12, ACCENT, false);
        LinearLayout r = row();
        Button paste = btn("Tempel", CARD2);
        paste.setOnClickListener(v -> {
            String[] parts = quick.getText().toString().trim().split(":", 4);
            if (parts.length < 2) { result.setText("Format quick paste tidak dikenal."); return; }
            host.setText(parts[0]); port.setText(parts[1]);
            if (parts.length > 2) user.setText(parts[2]);
            if (parts.length > 3) pass.setText(parts[3]);
            result.setText("Terisi dari quick paste. Tekan Simpan.");
        });
        r.addView(paste);
        Button test = btn("Uji format", CARD2);
        test.setOnClickListener(v -> result.setText(ujiFormatProxy(
                host.getText().toString(), port.getText().toString())));
        r.addView(test);
        c.addView(r);
        LinearLayout r2 = row();
        Button save = btn("Simpan", PURPLE);
        save.setOnClickListener(v -> {
            put(proxy, "type", String.valueOf(type.getSelectedItem()));
            put(proxy, "country", String.valueOf(country.getSelectedItem()));
            put(proxy, "host", host.getText().toString().trim());
            put(proxy, "port", port.getText().toString().trim());
            put(proxy, "user", user.getText().toString().trim());
            put(proxy, "pass", pass.getText().toString());
            put(a, "country", String.valueOf(country.getSelectedItem()));
            store.save();
            result.setText("Proxy tersimpan lokal. Routing WebView menyusul, belum aktif.");
            toast("Proxy " + a.optString("name") + " tersimpan");
        });
        r2.addView(save);
        Button remove = btn("Hapus proxy", RED);
        remove.setOnClickListener(v -> {
            put(proxy, "host", ""); put(proxy, "port", "");
            put(proxy, "user", ""); put(proxy, "pass", "");
            store.save();
            host.setText(""); port.setText(""); user.setText(""); pass.setText("");
            result.setText("Proxy dihapus.");
        });
        r2.addView(remove);
        c.addView(r2);
        c.addView(result);
    }

    private String ujiFormatProxy(String host, String port) {
        host = host.trim(); port = port.trim();
        if (host.isEmpty()) return "Format belum lengkap: host kosong.";
        if (host.contains(" ") || host.contains("/"))
            return "Format salah: host tidak boleh mengandung spasi atau /.";
        try {
            int p = Integer.parseInt(port);
            if (p < 1 || p > 65535) return "Format salah: port harus 1–65535.";
        } catch (NumberFormatException e) {
            return "Format salah: port harus angka.";
        }
        return "Format OK (hanya cek format, bukan uji koneksi).";
    }

    // ---------- Skill List ----------
    private void screenSkillList(LinearLayout col) {
        backBtn(col);
        header(col, "Skill List");
        JSONObject manager = store.manager();
        col.addView(tv("Skill terinstall pada akun Manager ("
                + (manager == null ? "belum ada Manager" : manager.optString("name")) + ") — total "
                + store.skills().length() + " skill.", 12, MUTED, false));
        for (String category : Store.CATEGORIES) {
            List<String> names = store.skillsInCategory(category);
            section(col, category + " (" + names.size() + ")");
            LinearLayout c = card(col);
            if (names.isEmpty()) c.addView(tv("(belum ada)", 12, MUTED, false));
            for (final String name : names) {
                LinearLayout r = row();
                r.addView(tv(name, 14, TEXT, false), new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                Button del = btn("Hapus", RED);
                del.setOnClickListener(v -> {
                    JSONArray arr = store.skills();
                    JSONArray kept = new JSONArray();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject s = arr.optJSONObject(i);
                        if (s != null && !(category.equals(s.optString("category"))
                                && name.equals(s.optString("name")))) kept.put(s);
                    }
                    put(store.data, "skills", kept);
                    store.save();
                    render();
                });
                r.addView(del);
                c.addView(r);
            }
        }
        section(col, "TAMBAH SKILL");
        final EditText name = input("Nama skill", "");
        final Spinner category = spinner(java.util.Arrays.asList(Store.CATEGORIES));
        col.addView(name); col.addView(category);
        Button add = wideBtn("Tambah Skill", PURPLE);
        add.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            if (n.isEmpty()) { toast("Nama skill wajib diisi"); return; }
            JSONObject s = new JSONObject();
            put(s, "name", n);
            put(s, "category", String.valueOf(category.getSelectedItem()));
            store.skills().put(s);
            store.save();
            render();
        });
        col.addView(add);
    }

    // ---------- Skill Transfer ----------
    private void screenSkillTransfer(LinearLayout col) {
        backBtn(col);
        header(col, "Skill Transfer");
        col.addView(tv("Pilih member dan kategori — semua skill kategori itu langsung "
                + "dipelajari member tersebut (catatan lokal).", 12, MUTED, false));
        final List<JSONObject> members = new ArrayList<>();
        List<String> names = new ArrayList<>();
        JSONArray arr = store.accounts();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a != null && a.optInt("id") != store.managerId()) {
                members.add(a); names.add(a.optString("name"));
            }
        }
        if (members.isEmpty()) {
            col.addView(tv("Belum ada member selain Manager.", 14, MUTED, false));
            return;
        }
        section(col, "MEMBER");
        final Spinner memberSpin = spinner(names);
        col.addView(memberSpin);
        section(col, "KATEGORI");
        final Spinner catSpin = spinner(java.util.Arrays.asList(Store.CATEGORIES));
        col.addView(catSpin);
        final TextView preview = tv("", 13, MUTED, false);
        col.addView(preview);
        Runnable updatePreview = () -> {
            String cat = String.valueOf(catSpin.getSelectedItem());
            List<String> skills = store.skillsInCategory(cat);
            JSONObject member = members.get(memberSpin.getSelectedItemPosition());
            preview.setText("Preview: " + skills.size() + " skill kategori " + cat
                    + " akan dipelajari " + member.optString("name") + ":\n"
                    + (skills.isEmpty() ? "(kosong)" : String.join(", ", skills)));
        };
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                updatePreview.run();
            }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        };
        memberSpin.setOnItemSelectedListener(listener);
        catSpin.setOnItemSelectedListener(listener);
        updatePreview.run();
        Button transfer = wideBtn("Transfer Skill", PURPLE);
        transfer.setOnClickListener(v -> {
            JSONObject member = members.get(memberSpin.getSelectedItemPosition());
            String cat = String.valueOf(catSpin.getSelectedItem());
            JSONArray learned = member.optJSONArray("learned");
            int added = 0;
            for (String skill : store.skillsInCategory(cat)) {
                boolean exists = false;
                for (int i = 0; i < learned.length(); i++)
                    if (skill.equals(learned.optString(i))) exists = true;
                if (!exists) { learned.put(skill); added++; }
            }
            store.save();
            toast(added == 0
                    ? member.optString("name") + " sudah mempelajari semua skill " + cat
                    : added + " skill " + cat + " dipelajari " + member.optString("name"));
            render();
        });
        col.addView(transfer);
        section(col, "STATUS LEARNED PER MEMBER");
        for (JSONObject member : members) {
            JSONArray learned = member.optJSONArray("learned");
            List<String> list = new ArrayList<>();
            for (int i = 0; i < learned.length(); i++) list.add(learned.optString(i));
            LinearLayout c = card(col);
            c.addView(tv(member.optString("name") + " — " + learned.length() + " skill",
                    15, TEXT, true));
            c.addView(tv(list.isEmpty() ? "(belum ada)" : String.join(", ", list),
                    12, MUTED, false));
        }
    }

    // ---------- Members & Ecosystem ----------
    private void screenMembers(LinearLayout col) {
        backBtn(col);
        header(col, "Members");
        JSONArray arr = store.accounts();
        if (arr.length() == 0)
            col.addView(tv("Belum ada member. Tambahkan akun pertama di beranda.",
                    14, MUTED, false));
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a == null) continue;
            LinearLayout c = card(col);
            c.addView(tv(a.optString("name") + (a.optInt("id") == store.managerId()
                    ? " — Manager Utama" : " — Member"), 15, TEXT, true));
            if (!a.optString("email").isEmpty())
                c.addView(tv(a.optString("email"), 12, MUTED, false));
            c.addView(tv("Division: " + a.optString("division", "-")
                    + " • Proxy " + a.optJSONObject("proxy").optString("country", "-"), 12, MUTED, false));
            JSONArray learned = a.optJSONArray("learned");
            List<String> list = new ArrayList<>();
            for (int j = 0; j < learned.length(); j++) list.add(learned.optString(j));
            c.addView(tv("Skill dipelajari (" + learned.length() + "): "
                    + (list.isEmpty() ? "-" : String.join(", ", list)), 12, MUTED, false));
        }
    }

    private void screenEcosystem(LinearLayout col) {
        backBtn(col);
        header(col, "Ecosystem");
        int inbox = 0, learned = 0, proxyFilled = 0;
        JSONArray arr = store.accounts();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a == null) continue;
            inbox += a.optJSONArray("inbox").length();
            learned += a.optJSONArray("learned").length();
            if (!a.optJSONObject("proxy").optString("host").isEmpty()) proxyFilled++;
        }
        LinearLayout c = card(col);
        c.addView(tv("Activity Statistics (hitungan lokal)", 16, TEXT, true));
        c.addView(tv("Akun: " + arr.length(), 14, MUTED, false));
        c.addView(tv("Division: " + store.divisions().length(), 14, MUTED, false));
        c.addView(tv("Skill Manager: " + store.skills().length(), 14, MUTED, false));
        c.addView(tv("Skill dipelajari member: " + learned, 14, MUTED, false));
        c.addView(tv("Pesan inbox/broadcast: " + inbox, 14, MUTED, false));
        c.addView(tv("Proxy terisi host: " + proxyFilled + " akun", 14, MUTED, false));
        JSONObject manager = store.manager();
        c.addView(tv("Manager: " + (manager == null ? "belum ada" : manager.optString("name")),
                14, MUTED, false));
    }

    // ---------- Muse Talk / ruang division ----------
    private void screenChat(LinearLayout col, final String room) {
        LinearLayout top = row();
        Button back = btn("← Kembali", CARD2);
        back.setOnClickListener(v -> { page = "settings"; render(); });
        top.addView(back);
        if (!room.equals("Muse Talk")) {
            Button gear = btn("⚙ Edit Division", CARD2);
            gear.setOnClickListener(v -> dialogEditDivision(room));
            top.addView(gear);
        }
        col.addView(top);
        header(col, room.equals("Muse Talk") ? "Muse Talk" : "# " + room);
        JSONObject div = store.divisionByName(room);
        if (div != null) {
            List<String> memberNames = new ArrayList<>();
            JSONArray members = div.optJSONArray("members");
            for (int i = 0; i < members.length(); i++) {
                JSONObject a = store.accountById(members.optInt(i));
                if (a != null) memberNames.add(a.optString("name"));
            }
            col.addView(tv("Anggota: " + String.join(", ", memberNames), 12, MUTED, false));
        }
        JSONArray messages = store.chatRoom(room);
        if (messages.length() == 0)
            col.addView(tv("Belum ada pesan. Chat ini lokal di HP ini.", 12, MUTED, false));
        for (int i = 0; i < messages.length(); i++) {
            JSONObject m = messages.optJSONObject(i);
            if (m == null) continue;
            LinearLayout c = card(col);
            c.addView(tv(m.optString("from") + " • " + m.optString("time"), 11, ACCENT, true));
            c.addView(tv(m.optString("text"), 15, TEXT, false));
        }
        final EditText input = input("Tulis pesan…", "");
        col.addView(input);
        Button send = wideBtn("Kirim", PURPLE);
        send.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) return;
            JSONObject m = new JSONObject();
            JSONObject manager = store.manager();
            put(m, "from", manager == null ? "Manager" : manager.optString("name"));
            put(m, "text", text); put(m, "time", now());
            store.chatRoom(room).put(m);
            store.save();
            render();
        });
        col.addView(send);
    }

    private void dialogTambahDivision() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));
        final EditText name = input("Nama division", "");
        box.addView(name);
        box.addView(tv("Pilih anggota:", 13, TEXT, true));
        final List<CheckBox> checks = new ArrayList<>();
        final List<Integer> ids = new ArrayList<>();
        JSONArray arr = store.accounts();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a == null) continue;
            CheckBox cb = new CheckBox(this);
            cb.setText(a.optString("name")); cb.setTextColor(TEXT);
            checks.add(cb); ids.add(a.optInt("id"));
            box.addView(cb);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        new AlertDialog.Builder(this)
                .setTitle("Tambah Division").setView(scroll)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Tambah", (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) { toast("Nama division wajib diisi"); return; }
                    if (store.divisionByName(n) != null) {
                        toast("Division itu sudah ada"); return;
                    }
                    JSONObject div = new JSONObject();
                    put(div, "name", n);
                    JSONArray members = new JSONArray();
                    for (int i = 0; i < checks.size(); i++)
                        if (checks.get(i).isChecked()) members.put(ids.get(i));
                    put(div, "members", members);
                    store.divisions().put(div);
                    store.save();
                    toast("Division " + n + " ditambahkan");
                    render();
                }).show();
    }

    private void dialogEditDivision(final String room) {
        final JSONObject div = store.divisionByName(room);
        if (div == null) return;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));
        final EditText name = input("Nama division", room);
        box.addView(name);
        box.addView(tv("Anggota:", 13, TEXT, true));
        JSONArray current = div.optJSONArray("members");
        final List<CheckBox> checks = new ArrayList<>();
        final List<Integer> ids = new ArrayList<>();
        JSONArray arr = store.accounts();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a == null) continue;
            CheckBox cb = new CheckBox(this);
            cb.setText(a.optString("name")); cb.setTextColor(TEXT);
            for (int j = 0; j < current.length(); j++)
                if (current.optInt(j) == a.optInt("id")) cb.setChecked(true);
            checks.add(cb); ids.add(a.optInt("id"));
            box.addView(cb);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Edit Division").setView(scroll)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) { toast("Nama wajib diisi"); return; }
                    put(div, "name", n);
                    JSONArray members = new JSONArray();
                    for (int i = 0; i < checks.size(); i++)
                        if (checks.get(i).isChecked()) members.put(ids.get(i));
                    put(div, "members", members);
                    store.save();
                    page = "chat:" + n;
                    render();
                });
        if (store.divisions().length() > 1) {
            builder.setNeutralButton("Hapus Division", (d, w) ->
                    new AlertDialog.Builder(this)
                            .setTitle("Hapus division " + room + "?")
                            .setMessage("Anggotanya tidak ikut terhapus, hanya keluar dari division.")
                            .setNegativeButton("Batal", null)
                            .setPositiveButton("Ya, Hapus", (d2, w2) -> {
                                JSONArray kept = new JSONArray();
                                JSONArray divs = store.divisions();
                                for (int i = 0; i < divs.length(); i++) {
                                    JSONObject x = divs.optJSONObject(i);
                                    if (x != null && !room.equals(x.optString("name")))
                                        kept.put(x);
                                }
                                put(store.data, "divisions", kept);
                                store.save();
                                page = "settings";
                                render();
                            }).show());
        }
        builder.show();
    }
}
