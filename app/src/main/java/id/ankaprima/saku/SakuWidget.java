package id.ankaprima.saku;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

public final class SakuWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager manager, int[] ids) {
        for (int id : ids) render(c, manager, id);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager manager, int id, Bundle options) {
        render(c, manager, id);
    }

    private void render(Context c, AppWidgetManager manager, int id) {
        RemoteViews views = new RemoteViews(c.getPackageName(), R.layout.widget);
        int width = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        int label = width >= 268*c.getResources().getConfiguration().fontScale ? View.VISIBLE : View.GONE;
        views.setViewVisibility(R.id.write_text, label);
        views.setViewVisibility(R.id.checklist_text, label);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent home = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        views.setOnClickPendingIntent(R.id.home, PendingIntent.getActivity(c, 0, home, flags));
        for (int mode=0; mode<2; mode++) {
            Intent editor = new Intent(c, EditorActivity.class).putExtra("list", mode==1)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            views.setOnClickPendingIntent(mode==0 ? R.id.write : R.id.checklist,
                PendingIntent.getActivity(c, mode+1, editor, flags));
        }
        manager.updateAppWidget(id, views);
    }
}
