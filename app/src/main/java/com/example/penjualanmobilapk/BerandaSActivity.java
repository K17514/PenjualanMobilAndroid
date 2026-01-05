package com.example.penjualanmobilapk;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class BerandaSActivity extends AppCompatActivity {
    Button btnMobil, btnPembeli, btnPaket, btnCash, btnKredit, btnCicilan, btnLogout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_berandas);

        btnMobil=findViewById(R.id.tombolmobil);
        btnPembeli=findViewById(R.id.tombolpembeli);
        btnPaket = findViewById(R.id.tombolpaket);
        btnCash=findViewById(R.id.tombolbeli);
        btnKredit=findViewById(R.id.tombolkredit);
        btnCicilan=findViewById(R.id.tombolcicil);
        btnLogout = findViewById(R.id.tombollogout);


        btnMobil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaSActivity.this, DataMobilActivity.class);
                startActivity(intent);
            }
        });

        btnPembeli.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaSActivity.this, DataPembeliActivity.class);
                startActivity(intent);
            }
        });

        btnPaket.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaSActivity.this, DataPaketKreditActivity.class);
                startActivity(intent);
            }
        });

        btnCash.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaSActivity.this, DataBeliCashActivity.class);
                startActivity(intent);
            }
        });

        btnKredit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaSActivity.this, DataBeliKreditActivity.class);
                startActivity(intent);
            }
        });

        btnCicilan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaSActivity.this, DataCicilanActivity.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaSActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}