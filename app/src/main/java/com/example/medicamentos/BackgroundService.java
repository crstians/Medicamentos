package com.example.medicamentos;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class BackgroundService extends Service {

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String nomeMedicamento = intent.getStringExtra("nomeMedicamento");
        String horarioTexto = intent.getStringExtra("horarioMedicamento");

        final String nomeFinal = (nomeMedicamento != null) ? nomeMedicamento : "Medicamento";

        if (horarioTexto == null || !horarioTexto.contains(":")) {
            stopSelf();
            return START_NOT_STICKY;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Calendar agora = Calendar.getInstance();
                    Calendar alvo = Calendar.getInstance();

                    String[] partes = horarioTexto.split(":");
                    alvo.set(Calendar.HOUR_OF_DAY, Integer.parseInt(partes[0]));
                    alvo.set(Calendar.MINUTE, Integer.parseInt(partes[1]));
                    alvo.set(Calendar.SECOND, 0);

                    long diferencaTotal = alvo.getTimeInMillis() - agora.getTimeInMillis();

                    long quinzeMinutosMs = 15 * 60 * 1000;

                    if (diferencaTotal > quinzeMinutosMs) {
                        Thread.sleep(diferencaTotal - quinzeMinutosMs);
                        showNotification("Prepare-se", "Faltam 15 minutos para tomar: " + nomeFinal);

                        Thread.sleep(quinzeMinutosMs);
                        showNotification(getString(R.string.notificacao_titulo), getString(R.string.notificacao_texto, nomeFinal));

                    } else if (diferencaTotal > 0) {
                        Thread.sleep(diferencaTotal);
                        showNotification(getString(R.string.notificacao_titulo), getString(R.string.notificacao_texto, nomeFinal));

                    } else if (diferencaTotal > -5 * 60 * 1000) {
                        showNotification(getString(R.string.notificacao_titulo), getString(R.string.notificacao_texto, nomeFinal));

                    } else {
                    }

                    stopSelf();

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        return START_STICKY;
    }

    private void showNotification(String titulo, String texto) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, AppCanalComunicacao.CHANNEL_ID)
                .setContentTitle(titulo)
                .setContentText(texto)
                .setSmallIcon(R.drawable.pilula)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            int idUnico = (int) System.currentTimeMillis();
            notificationManager.notify(idUnico, notification);
        }
    }
}