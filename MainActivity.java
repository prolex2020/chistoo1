package ru.nosweets.tracker;
import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.time.*;

public class MainActivity extends Activity {
    static final String[] MONTHS = {"Январь","Февраль","Март","Апрель","Май","Июнь","Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"};
    Store store;
    YearMonth month = YearMonth.now();
    LinearLayout root;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(12);
        root.setPadding(pad, dp(24), pad, pad);
        root.setBackgroundColor(Color.rgb(244, 248, 245));
        ScrollView s = new ScrollView(this);
        s.addView(root);
        setContentView(s);
    }
    @Override protected void onResume() { super.onResume(); draw(); }

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setGravity(Gravity.CENTER);
        return t;
    }
    LinearLayout row() { LinearLayout r = new LinearLayout(this); root.addView(r); return r; }
    void cell(LinearLayout r, View v, int height) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(height), 1);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        r.addView(v, lp);
    }
    Button button(String s, Runnable action) {
        Button b = new Button(this);
        b.setText(s);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    void draw() {
        root.removeAllViews();
        int dark = Color.rgb(24, 60, 45);
        root.addView(text(String.valueOf(store.streak()), 72, Color.rgb(35, 145, 85)));
        root.addView(text("дней подряд без сладкого и чипсов", 16, dark));
        root.addView(text(store.stats(), 18, dark));
        root.addView(button("Отметить сегодня", () -> edit(LocalDate.now())));

        LinearLayout head = row();
        cell(head, button("‹", () -> { month = month.minusMonths(1); draw(); }), 52);
        head.addView(text(MONTHS[month.getMonthValue() - 1] + " " + month.getYear(), 18, dark), new LinearLayout.LayoutParams(0, -1, 3));
        cell(head, button("›", () -> { month = month.plusMonths(1); draw(); }), 52);

        LinearLayout r = row();
        for (String d : new String[]{"Пн","Вт","Ср","Чт","Пт","Сб","Вс"}) cell(r, text(d, 13, Color.GRAY), 24);

        LocalDate today = LocalDate.now();
        int shift = month.atDay(1).getDayOfWeek().getValue() - 1;
        int cells = (shift + month.lengthOfMonth() + 6) / 7 * 7;
        for (int i = 0; i < cells; i++) {
            if (i % 7 == 0) r = row();
            int n = i - shift + 1;
            if (n < 1 || n > month.lengthOfMonth()) { cell(r, new View(this), 56); continue; }
            LocalDate d = month.atDay(n);
            boolean ok = store.ok(d);
            boolean fail = !ok && d.isBefore(today) && !d.isBefore(store.start());
            String mark = ok ? "✓" : fail ? "✗" : " ";
            TextView t = text(n + (store.note(d).isEmpty() ? "" : " •") + "\n" + mark, 14, ok || fail ? Color.WHITE : dark);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(8));
            bg.setColor(ok ? Color.rgb(35, 145, 85) : fail ? Color.rgb(205, 70, 70) : Color.WHITE);
            if (d.equals(today)) bg.setStroke(dp(2), dark);
            t.setBackground(bg);
            if (!d.isAfter(today)) t.setOnClickListener(v -> edit(d));
            cell(r, t, 56);
        }
    }

    void edit(LocalDate d) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        CheckBox check = new CheckBox(this);
        check.setText("Не ел сладкое и чипсы");
        check.setChecked(store.ok(d));
        EditText note = new EditText(this);
        note.setHint("Комментарий");
        note.setText(store.note(d));
        box.addView(check);
        box.addView(note);
        new AlertDialog.Builder(this)
            .setTitle(d.getDayOfMonth() + "." + d.getMonthValue() + "." + d.getYear())
            .setView(box)
            .setPositiveButton("Сохранить", (x, y) -> {
                store.save(d, check.isChecked(), note.getText().toString().trim());
                StreakWidget.refresh(this);
                draw();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }
}
