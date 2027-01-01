package ru.nosweets.tracker;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;

public class StreakWidget extends AppWidgetProvider {
    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        refresh(c);
    }
    static void refresh(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.count, String.valueOf(new Store(c).streak()));
        v.setOnClickPendingIntent(R.id.box, PendingIntent.getActivity(c, 0,
            new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, StreakWidget.class), v);
    }
}
