package com.example.audioaulas;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Button btn_play, btn_stop;
    private Intent intent;
    private int id;
    private RadioGroup radioGroup;
    private TextView textAulaAtual, textTempo;
    private ProgressBar progressBar;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable atualizarTela = new Runnable() {
        @Override
        public void run() {
            atualizarProgresso();
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btn_play = findViewById(R.id.buttonPlay);
        btn_stop = findViewById(R.id.buttonStop);
        radioGroup = findViewById(R.id.radioGroup);
        textAulaAtual = findViewById(R.id.textAulaAtual);
        textTempo = findViewById(R.id.textTempo);
        progressBar = findViewById(R.id.progressBar);
        intent = new Intent(this, MyService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
            }
        }

        btn_stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopService(intent);
            }
        });

        btn_play.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                selectAula();
                int radioId = radioGroup.getCheckedRadioButtonId();
                RadioButton rb = findViewById(radioId);
                String songName = rb.getText().toString();
                intent.putExtra("song_id", id);
                intent.putExtra("song_name", songName);
                intent.putExtra("radio_id", radioId);
                startForegroundService(intent);
            }
        });
    }

    public void selectAula() {
        int id = radioGroup.getCheckedRadioButtonId();
        if (id == R.id.radioButton) {
            this.id = R.raw.aula_service;
        } else if (id == R.id.radioButton2) {
            this.id = R.raw.aula_broadcast;
        }
    }

    private void atualizarProgresso() {
        if (MyService.isPlaying) {
            int posicao = MyService.getPosicaoAtual();
            int duracao = MyService.getDuracaoTotal();

            textAulaAtual.setText("Em reprodução: " + MyService.currentAula);
            progressBar.setMax(duracao);
            progressBar.setProgress(posicao);
            textTempo.setText(formatarTempo(posicao) + " de " + formatarTempo(duracao));

            if (MyService.currentRadioId != -1 && radioGroup.getCheckedRadioButtonId() != MyService.currentRadioId) {
                radioGroup.check(MyService.currentRadioId);
            }
            setSelecaoHabilitada(false);
        } else {
            textAulaAtual.setText("Nenhuma aula em reprodução");
            progressBar.setProgress(0);
            textTempo.setText("00:00 de 00:00");
            setSelecaoHabilitada(true);
        }
    }

    private void setSelecaoHabilitada(boolean habilitada) {
        for (int i = 0; i < radioGroup.getChildCount(); i++) {
            radioGroup.getChildAt(i).setEnabled(habilitada);
        }
    }

    public static String formatarTempo(int milissegundos) {
        int totalSegundos = Math.max(milissegundos, 0) / 1000;
        int minutos = totalSegundos / 60;
        int segundos = totalSegundos % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.removeCallbacks(atualizarTela);
        handler.post(atualizarTela);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(atualizarTela);
    }
}
