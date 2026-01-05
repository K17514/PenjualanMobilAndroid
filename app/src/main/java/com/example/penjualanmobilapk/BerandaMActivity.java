package com.example.penjualanmobilapk;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class BerandaMActivity extends AppCompatActivity {
    Button btnCash, btnKredit, btnCicilan, btnLogout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_berandam);

        btnCash=findViewById(R.id.tombolbayarcash);
        btnKredit=findViewById(R.id.tombolbelikredit);
        btnCicilan = findViewById(R.id.tombolbayarcicil);
        btnLogout = findViewById(R.id.tombollogout);

        btnCash.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaMActivity.this, LaporanCashActivity.class);
                startActivity(intent);
            }
        });

        btnKredit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaMActivity.this, LaporanKreditActivity.class);
                startActivity(intent);
            }
        });

        btnCicilan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaMActivity.this, LaporanBayarActivity.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BerandaMActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}