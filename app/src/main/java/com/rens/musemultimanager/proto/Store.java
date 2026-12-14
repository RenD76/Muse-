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
            catch (JSONException e) { data = seed(); save(); }
        }
    }

    public void save() { prefs.edit().putString("data", data.toString()).apply(); }

    private JSONObject seed() {
        JSONObject d = new JSONObject();
        try {
            JSONArray accounts = new JSONArray();
            accounts.put(account(1, "Akun 1", "", "Amerika Serikat", "\uD83C\uDDFA\uD83C\uDDF8", 1));
            accounts.put(account(2, "Akun 2", "", "Brazil", "\uD83C\uDDE7\uD83C\uDDF7", 2));
            accounts.put(account(3, "Akun 3", "", "Singapura", "\uD83C\uDDF8\uD83C\uDDEC", 3));
            d.put("accounts", accounts);
            d.put("managerId", 1);
            d.put("nextId", 4);
            d.put("keepSlot", false);

            JSONArray divisions = new JSONArray();
            JSONObject kantor = new JSONObject();
            kantor.put("name", "Kantor");
            kantor.put("members", new JSONArray().put(1).put(2).put(3));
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
        a.put("country", country); a.put("flag", flag); a.put("slot", slot);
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
    public int managerId() { return data.optInt("managerId", 1); }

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

    public JSONObject addAccount(String name, String email) {
        int id = data.optInt("nextId", 4);
        try {
            JSONObject a = account(id, name, email, "", "", ((id - 1) % 3) + 1);
            accounts().put(a);
            data.put("nextId", id + 1);
            JSONObject kantor = divisionByName("Kantor");
            if (kantor != null) kantor.optJSONArray("members").put(id);
            save();
            return a;
        } catch (JSONException e) { return null; }
    }

    public void deleteAccount(int id) {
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
