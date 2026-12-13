package com.example.audioaulas;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.RequiresApi;

public class MyService extends Service {
    private static MediaPlayer mediaPlayer;
    public static boolean isPlaying = false;
    public static String currentAula = "";
    public static int currentRadioId = -1;

    public MyService() {
    }

    @SuppressLint("ForegroundServiceType")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!isPlaying && intent != null) {
            int song_id = intent.getIntExtra("song_id", 0);
            String song_name = intent.getStringExtra("song_name");
            int radio_id = intent.getIntExtra("radio_id", -1);
            if (song_id != 0) {
                mediaPlayer = MediaPlayer.create(this, song_id);
                currentAula = song_name;
                currentRadioId = radio_id;
                isPlaying = true;
                playSong();
            }
        }

        final String CHANNELID = "AudioAulas ID";
        NotificationChannel notificationChannel = new NotificationChannel(CHANNELID, CHANNELID, NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(notificationChannel);
        Notification.Builder notification = new Notification.Builder(this, CHANNELID)
                .setContentText("Reproduzindo: " + currentAula)
                .setContentTitle("AudioAulas")
                .setSmallIcon(R.drawable.ic_headphones);
        startForeground(1001, notification.build());

        return START_NOT_STICKY;
    }

    public void playSong() {
        if (mediaPlayer != null) {
            mediaPlayer.start();
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    mediaPlayer.release();
                    mediaPlayer = null;
                    isPlaying = false;
                    currentAula = "";
                    stopForeground(STOP_FOREGROUND_REMOVE);
                    stopSelf();
                }
            });
        }
    }

    public static int getPosicaoAtual() {
        if (isPlaying && mediaPlayer != null) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    public static int getDuracaoTotal() {
        if (isPlaying && mediaPlayer != null) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        isPlaying = false;
        currentAula = "";
        stopForeground(STOP_FOREGROUND_REMOVE);
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
