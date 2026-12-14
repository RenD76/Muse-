package com.rens.musemultimanager.proto;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Penyimpanan lokal (SharedPreferences + JSON). Tanpa server, tanpa password akun Muse. */
public class Store {
    /** Jumlah profil WebView terisolasi (Slot1..Slot12Activity). */
    public static final int MAX_SLOTS = 12;
    // Nama prefs dipertahankan dari v0.2 agar data lokal lama terbaca saat upgrade.
    private static final String PREFS = "muse_multi_manager_v02";
    private final SharedPreferences prefs;
    public JSONObject data;

    public static final String[] CATEGORIES = {
            "Video & Konten", "Karakter & Visual", "Game", "Coding & Testing",
            "Audit & Keamanan", "Pemasaran & Copywriting", "Gaya Desain", "Lainnya"
    };
    public static final String[] COUNTRIES = {
            "Amerika Serikat", "Brazil", "Singapura", "Indonesia", "Jepang",
            "Korea Selatan", "Inggris", "Jerman", "Belanda", "India", "Australia", "Kanada"
    };

    public Store(Context ctx) {
        prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = prefs.getString("data", null);
        if (raw == null) {
            data = seed();
            save();
        } else {
            try { data = new JSONObject(raw); }
            catch (JSONException e) { data = seed(); }
        }
        removeSeedAccountsOnce();
        migrateSlots();
        save();
    }


    /**
     * Migrasi fresh v0.3 (sekali saja): hapus akun seed percobaan v0.2
     * (Akun 1/2/3) agar beranda kosong. Akun buatan pengguna sendiri tidak
     * dihapus. Slot seed ditandai kotor agar sesi login lama dibersihkan
     * sebelum slot dipakai akun baru. Flag mencegah akun baru bernama
     * "Akun 1" ikut terhapus pada pembukaan berikutnya.
     */
    private void removeSeedAccountsOnce() {
        if (data.optBoolean("v03FreshMigrated", false)) return;
        try {
            data.put("v03FreshMigrated", true);
            if (data.optJSONArray("dirtySlots") == null)
                data.put("dirtySlots", new JSONArray());
            JSONArray arr = accounts();
            if (arr == null) return;
            JSONArray kept = new JSONArray();
            java.util.Set<Integer> removedIds = new java.util.HashSet<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject a = arr.optJSONObject(i);
                if (a == null) continue;
                int id = a.optInt("id");
                boolean isSeed = id >= 1 && id <= 3
                        && ("Akun " + id).equals(a.optString("name"));
                if (isSeed) {
                    removedIds.add(id);
                    int slot = slotOf(a);
                    if (slot >= 1 && slot <= MAX_SLOTS && !isDirtySlot(slot))
                        data.optJSONArray("dirtySlots").put(slot);
                } else {
                    kept.put(a);
                }
            }
            if (removedIds.isEmpty()) return;
            data.put("accounts", kept);
            JSONArray divs = divisions();
            if (divs != null) {
                for (int i = 0; i < divs.length(); i++) {
                    JSONObject div = divs.optJSONObject(i);
                    if (div == null) continue;
                    JSONArray members = div.optJSONArray("members");
                    JSONArray keptM = new JSONArray();
                    if (members != null) {
                        for (int j = 0; j < members.length(); j++)
                            if (!removedIds.contains(members.optInt(j)))
                                keptM.put(members.optInt(j));
                    }
                    div.put("members", keptM);
                }
            }
            // Manager terhapus -> akun tersisa pertama jadi Manager, atau kosong.
            if (removedIds.contains(managerId())) {
                data.put("managerId", kept.length() > 0
                        ? kept.optJSONObject(0).optInt("id") : 0);
            }
        } catch (JSONException ignored) { }
    }

    /**
     * Migrasi v0.2 -> v0.3: setiap akun wajib punya slotIndex unik 1..12.
     * Akun yang slot lamanya belum dipakai akun lain
     * mempertahankan slotnya sehingga sesi login tidak hilang. Akun tambahan
     * v0.2 yang dulu berbagi profil diberi slot bebas berikutnya dan ditandai
     * needsReset agar profil barunya dibersihkan sebelum halaman login dimuat.
     */
    private void migrateSlots() {
        try {
            if (data.optJSONArray("dirtySlots") == null)
                data.put("dirtySlots", new JSONArray());
            JSONArray arr = accounts();
            if (arr == null) return;
            boolean[] used = new boolean[MAX_SLOTS + 1];
            // Lintasan 1: pertahankan slot lama yang valid dan belum diklaim.
            for (int i = 0; i < arr.length(); i++) {
                JSONObject a = arr.optJSONObject(i);
                if (a == null) continue;
                int slot = a.optInt("slotIndex", a.optInt("slot", 0));
                if (slot >= 1 && slot <= MAX_SLOTS && !used[slot]) {
                    used[slot] = true;
                    a.put("slotIndex", slot);
                    a.put("slot", slot);
                } else {
                    a.put("slotIndex", 0);
                }
            }
            // Lintasan 2: akun tanpa slot unik mendapat slot bebas terkecil.
            for (int i = 0; i < arr.length(); i++) {
                JSONObject a = arr.optJSONObject(i);
                if (a == null || a.optInt("slotIndex", 0) != 0) continue;
                int free = smallestFreeSlot(used);
                a.put("slotIndex", free);
                a.put("slot", free);
                if (free > 0) {
                    used[free] = true;
                    // Profil ini mungkin berisi sesi akun lain dari masa berbagi
                    // profil v0.2 / akun terhapus: bersihkan sebelum login.
                    a.put("needsReset", true);
                }
            }
        } catch (JSONException ignored) { }
    }

    private int smallestFreeSlot(boolean[] used) {
        for (int s = 1; s <= MAX_SLOTS; s++) if (!used[s]) return s;
        return 0;
    }

    /** Slot bebas terkecil yang belum dipakai akun aktif, 0 bila 12 slot penuh. */
    public int freeSlot() {
        boolean[] used = new boolean[MAX_SLOTS + 1];
        JSONArray arr = accounts();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject a = arr.optJSONObject(i);
                if (a == null) continue;
                int slot = slotOf(a);
                if (slot >= 1 && slot <= MAX_SLOTS) used[slot] = true;
            }
        }
        return smallestFreeSlot(used);
    }

    public int slotOf(JSONObject a) {
        return a == null ? 0 : a.optInt("slotIndex", a.optInt("slot", 0));
    }

    private boolean isDirtySlot(int slot) {
        JSONArray dirty = data.optJSONArray("dirtySlots");
        if (dirty == null) return false;
        for (int i = 0; i < dirty.length(); i++)
            if (dirty.optInt(i) == slot) return true;
        return false;
    }

    /** Dipanggil setelah flag needsReset diteruskan ke SlotActivity. */
    public void clearNeedsReset(int accountId) {
        JSONObject a = accountById(accountId);
        if (a == null) return;
        try { a.put("needsReset", false); } catch (JSONException ignored) { }
        JSONArray dirty = data.optJSONArray("dirtySlots");
        if (dirty != null) {
            JSONArray kept = new JSONArray();
            for (int i = 0; i < dirty.length(); i++)
                if (dirty.optInt(i) != slotOf(a)) kept.put(dirty.optInt(i));
            try { data.put("dirtySlots", kept); } catch (JSONException ignored) { }
        }
        save();
    }

    public void save() { prefs.edit().putString("data", data.toString()).apply(); }

    private JSONObject seed() {
        JSONObject d = new JSONObject();
        try {
            // Fresh: tanpa akun seed. Akun pertama yang ditambah jadi Manager.
            d.put("accounts", new JSONArray());
            d.put("managerId", 0);
            d.put("nextId", 1);
            d.put("v03FreshMigrated", true);
            d.put("keepSlot", false);
            d.put("dirtySlots", new JSONArray());

            JSONArray divisions = new JSONArray();
            JSONObject kantor = new JSONObject();
            kantor.put("name", "Kantor");
            kantor.put("members", new JSONArray());
            divisions.put(kantor);
            d.put("divisions", divisions);

            JSONArray skills = new JSONArray();
            String[][] seedSkills = {
                    {"Video & Konten", "animated-shorts-kit"}, {"Video & Konten", "hyperframes"},
                    {"Video & Konten", "remotion-skills"}, {"Video & Konten", "OpenMontage"},
                    {"Video & Konten", "gsap-skills"}, {"Video & Konten", "video-shotcraft"},
                    {"Video & Konten", "motionmaxxing"}, {"Video & Konten", "youtube-clipper"},
                    {"Karakter & Visual", "blender-mcp"}, {"Karakter & Visual", "blender-skills"},
                    {"Karakter & Visual", "dream-loop"}, {"Karakter & Visual", "anatomy"},
                    {"Karakter & Visual", "3dviz-pro-max"},
                    {"Game", "threejs-game-skills"}
            };
            for (String[] s : seedSkills) {
                JSONObject o = new JSONObject();
                o.put("category", s[0]); o.put("name", s[1]);
                skills.put(o);
            }
            d.put("skills", skills);
            d.put("chat", new JSONObject());
        } catch (JSONException ignored) { }
        return d;
    }

    private JSONObject account(int id, String name, String email, String country, String flag, int slot)
            throws JSONException {
        JSONObject a = new JSONObject();
        a.put("id", id); a.put("name", name); a.put("email", email);
        a.put("country", country); a.put("flag", flag);
        a.put("slotIndex", slot); a.put("slot", slot); a.put("needsReset", false);
        a.put("division", "Kantor"); a.put("status", "Aktif");
        a.put("inbox", new JSONArray()); a.put("learned", new JSONArray());
        JSONObject proxy = new JSONObject();
        proxy.put("type", "HTTP"); proxy.put("country", country);
        proxy.put("host", ""); proxy.put("port", ""); proxy.put("user", ""); proxy.put("pass", "");
        a.put("proxy", proxy);
        return a;
    }

    public JSONArray accounts() { return data.optJSONArray("accounts"); }
    public JSONArray divisions() { return data.optJSONArray("divisions"); }
    public JSONArray skills() { return data.optJSONArray("skills"); }
    public int managerId() { return data.optInt("managerId", 0); }

    public JSONObject accountById(int id) {
        JSONArray arr = accounts();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a != null && a.optInt("id") == id) return a;
        }
        return null;
    }

    public JSONObject manager() { return accountById(managerId()); }

    public void setManager(int id) {
        try { data.put("managerId", id); } catch (JSONException ignored) { }
        save();
    }

    /** Null bila 12 slot penuh. Akun baru selalu mendapat profil terisolasi sendiri. */
    public JSONObject addAccount(String name, String email) {
        int slot = freeSlot();
        if (slot == 0) return null;
        int id = data.optInt("nextId", 4);
        try {
            JSONObject a = account(id, name, email, "", "", slot);
            // Slot bekas akun terhapus harus dibersihkan sebelum login baru.
            if (isDirtySlot(slot)) a.put("needsReset", true);
            accounts().put(a);
            data.put("nextId", id + 1);
            JSONObject kantor = divisionByName("Kantor");
            if (kantor != null) kantor.optJSONArray("members").put(id);
            // Akun pertama (belum ada Manager) otomatis Manager Utama.
            if (manager() == null) data.put("managerId", id);
            save();
            return a;
        } catch (JSONException e) { return null; }
    }

    public void deleteAccount(int id) {
        // Catat slot akun terhapus sebagai kotor: bila dialokasikan ulang,
        // profilnya wajib dibersihkan dulu agar sesi lama tidak muncul.
        JSONObject victim = accountById(id);
        if (victim != null && slotOf(victim) > 0 && !isDirtySlot(slotOf(victim))) {
            JSONArray dirty = data.optJSONArray("dirtySlots");
            if (dirty == null) {
                dirty = new JSONArray();
                try { data.put("dirtySlots", dirty); } catch (JSONException ignored) { }
            }
            dirty.put(slotOf(victim));
        }
        JSONArray arr = accounts();
        JSONArray kept = new JSONArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a != null && a.optInt("id") != id) kept.put(a);
        }
        try { data.put("accounts", kept); } catch (JSONException ignored) { }
        JSONArray divs = divisions();
        for (int i = 0; i < divs.length(); i++) {
            JSONObject div = divs.optJSONObject(i);
            if (div == null) continue;
            JSONArray members = div.optJSONArray("members");
            JSONArray keptM = new JSONArray();
            for (int j = 0; j < members.length(); j++)
                if (members.optInt(j) != id) keptM.put(members.optInt(j));
            try { div.put("members", keptM); } catch (JSONException ignored) { }
        }
        if (id == managerId()) {
            JSONArray remaining = accounts();
            try {
                data.put("managerId", remaining != null && remaining.length() > 0
                        ? remaining.optJSONObject(0).optInt("id") : 0);
            } catch (JSONException ignored) { }
        }
        // Akun warisan v0.2 yang belum kebagian slot (>12 akun) kini dapat
        // slot yang baru bebas, dengan reset wajib sebelum login.
        migrateSlots();
        save();
    }

    public JSONObject divisionByName(String name) {
        JSONArray divs = divisions();
        for (int i = 0; i < divs.length(); i++) {
            JSONObject d = divs.optJSONObject(i);
            if (d != null && name.equals(d.optString("name"))) return d;
        }
        return null;
    }

    public List<String> skillsInCategory(String category) {
        List<String> out = new ArrayList<>();
        JSONArray arr = skills();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject s = arr.optJSONObject(i);
            if (s != null && category.equals(s.optString("category"))) out.add(s.optString("name"));
        }
        return out;
    }

    public JSONArray chatRoom(String room) {
        JSONObject chat = data.optJSONObject("chat");
        if (chat == null) {
            chat = new JSONObject();
            try { data.put("chat", chat); } catch (JSONException ignored) { }
        }
        JSONArray arr = chat.optJSONArray(room);
        if (arr == null) {
            arr = new JSONArray();
            try { chat.put(room, arr); } catch (JSONException ignored) { }
        }
        return arr;
    }
}
