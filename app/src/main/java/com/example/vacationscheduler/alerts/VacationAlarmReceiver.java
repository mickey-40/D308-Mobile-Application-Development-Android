package com.example.vacationscheduler.alerts;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.vacationscheduler.R;
import com.example.vacationscheduler.util.NotificationHelper;

public class VacationAlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String when  = intent.getStringExtra("when");
        int notifId  = intent.getIntExtra("notifId", (int) System.currentTimeMillis());

        android.util.Log.d("VACATION_ALARM", "onReceive: " + title + " / " + when + " / id=" + notifId);

        com.example.vacationscheduler.util.NotificationHelper.ensureChannel(context);

        androidx.core.app.NotificationCompat.Builder builder =
                new androidx.core.app.NotificationCompat.Builder(context, com.example.vacationscheduler.util.NotificationHelper.CHANNEL_ID)
                        .setSmallIcon(com.example.vacationscheduler.R.mipmap.ic_launcher)
                        .setContentTitle("Vacation Alert")
                        .setContentText(title + " is " + when + " today")
                        .setAutoCancel(true)
                        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT);

        try {
            androidx.core.app.NotificationManagerCompat.from(context).notify(notifId, builder.build());
        } catch (SecurityException ignored) { }
    }

}
