package ru.nosweets.tracker;
import android.content.*;
import java.time.LocalDate;

class Store {
    final SharedPreferences p;
    Store(Context c) {
        p = c.getSharedPreferences("days", 0);
        if (!p.contains("start")) p.edit().putString("start", LocalDate.now().toString()).apply();
    }
    LocalDate start() { return LocalDate.parse(p.getString("start", null)); }
    boolean ok(LocalDate d) { return p.getBoolean("ok_" + d, false); }
    String note(LocalDate d) { return p.getString("note_" + d, ""); }
    void save(LocalDate d, boolean ok, String note) {
        SharedPreferences.Editor e = p.edit().putBoolean("ok_" + d, ok).putString("note_" + d, note);
        if (ok && d.isBefore(start())) e.putString("start", d.toString());
        e.apply();
    }
    // Сегодняшний день без отметки серию не обрывает: он ещё не закончился
    int streak() {
        LocalDate d = LocalDate.now();
        if (!ok(d)) d = d.minusDays(1);
        int n = 0;
        while (ok(d)) { n++; d = d.minusDays(1); }
        return n;
    }
    String stats() {
        LocalDate today = LocalDate.now();
        int good = 0, all = 0;
        for (LocalDate d = start(); !d.isAfter(today); d = d.plusDays(1)) {
            if (ok(d)) good++;
            if (ok(d) || d.isBefore(today)) all++;
        }
        return "Чистых дней: " + good + " из " + all + " (" + (all == 0 ? 0 : Math.round(100f * good / all)) + "%)";
    }
}
