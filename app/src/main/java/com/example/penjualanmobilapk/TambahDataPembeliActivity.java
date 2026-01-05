package com.example.penjualanmobilapk;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class TambahDataPembeliActivity extends AppCompatActivity {
    EditText etKTP, etNama, etAlamat, etNohp;
    Button btnSimpan;
    private String URL;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_pembeli);
        String baseUrl = getResources().getString(R.string.base_url);
        URL = baseUrl + "Tambahpembeli.php";
        etKTP=findViewById(R.id.editktp);
        etNama=findViewById(R.id.editnama);
        etAlamat=findViewById(R.id.editalamat);
        etNohp=findViewById(R.id.editnohp);
        btnSimpan=findViewById(R.id.tombolsimpan);

        btnSimpan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ktp =etKTP.getText().toString().trim();
                String nama =etNama.getText().toString().trim();
                String alamat =etAlamat.getText().toString().trim();
                String nohp =etNohp.getText().toString().trim();

                if(ktp.isEmpty() || nama.isEmpty() || alamat.isEmpty() || nohp.isEmpty()){
                    Toast.makeText(TambahDataPembeliActivity.this, "Harap isi semua data", Toast.LENGTH_SHORT).show();
                } else {
                    simpanData(ktp,nama,alamat,nohp);
                }
            }
        });
    }
    private void simpanData(final String ktp,final String nama, final  String alamat, final String nohp){
        StringRequest stringRequest= new StringRequest(Request.Method.POST, URL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Toast.makeText(TambahDataPembeliActivity.this, response, Toast.LENGTH_SHORT).show();
                if (response.contains("Data berhasil ditambahkan")) {
                    startActivity(new Intent(TambahDataPembeliActivity.this, DataPembeliActivity.class));
                    finish();
                }
            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(TambahDataPembeliActivity.this, "Gagal Menyimpan Data", Toast.LENGTH_SHORT);
                        Log.e("Volley Error", error.toString());
                    }
                })
        {
            @Override
            protected Map<String, String> getParams(){
                Map<String, String> params=new HashMap<>();
                params.put("ktp",ktp);
                params.put("nama_pembeli",nama);
                params.put("alamat_pembeli",alamat);
                params.put("telp_pembeli",nohp);
                return params;
            }
        };
        RequestQueue requestQueue= Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}