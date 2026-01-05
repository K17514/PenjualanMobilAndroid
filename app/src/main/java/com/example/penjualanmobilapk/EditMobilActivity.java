package com.example.penjualanmobilapk;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class EditMobilActivity extends AppCompatActivity {
    EditText etMerk, etType, etWarna, etHarga;
    Button btnUpdate, btnBatal;

    String kodeMobil;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_mobil);

        etMerk=findViewById(R.id.editmerk);
        etType=findViewById(R.id.edittype);
        etWarna=findViewById(R.id.editwarna);
        etHarga=findViewById(R.id.editharga);
        btnUpdate=findViewById(R.id.btnUpdate);
        btnBatal=findViewById(R.id.btnBatal);

        Intent intent= getIntent();
        kodeMobil=intent.getStringExtra("kode_mobil");
        etMerk.setText(intent.getStringExtra("merk"));
        etType.setText(intent.getStringExtra("type"));
        etWarna.setText(intent.getStringExtra("warna"));
        etHarga.setText(intent.getStringExtra("harga"));

        btnUpdate.setOnClickListener(v ->
        {
            String merk=etMerk.getText().toString().trim();
            String type=etType.getText().toString().trim();
            String warna=etWarna.getText().toString().trim();
            String harga=etHarga.getText().toString().trim();
            if(merk.isEmpty() || type.isEmpty() || warna.isEmpty() || harga.isEmpty()){
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            }
            else {
                new UpdateData().execute(kodeMobil,merk,type,warna,harga);
            }

        });
        btnBatal.setOnClickListener(v -> finish());
    }
    private class UpdateData extends AsyncTask<String,Void,String>{
        @Override
        protected String doInBackground(String... params){
            String id=params[0];
            String merk=params[1];
            String type=params[2];
            String warna=params[3];
            String harga=params[4];

            try{
                String baseUrl = getResources().getString(R.string.base_url);
                URL url = new URL(baseUrl + "editmobil.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os=conn.getOutputStream();
                BufferedWriter writer=new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                String postData="kode_mobil="+ URLEncoder.encode(id,"UTF-8")+
                        "&merk="+ URLEncoder.encode(merk,"UTF-8")+
                        "&type="+ URLEncoder.encode(type,"UTF-8")+
                        "&warna="+ URLEncoder.encode(warna,"UTF-8")+
                        "&harga="+ URLEncoder.encode(harga,"UTF-8");
                writer.write(postData);
                writer.flush();
                writer.close();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb=new StringBuilder();
                String line;
                while ((line=reader.readLine())!=null){
                    sb.append(line);
                }
                reader.close();
                return sb.toString();
            }catch (Exception e){
                e.printStackTrace();
                return "{\"status\":0,\"message\":\"Error mengubah data\"}";
            }
        }
        @Override
        protected void onPostExecute(String result){
            try{
                JSONObject response=new JSONObject(result);
                int status = response.getInt("status");
                String message=response.getString("message");
                if(status==1){
                    Toast.makeText(EditMobilActivity.this,"Update berhasil", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }else{
                    Toast.makeText(EditMobilActivity.this,"Update gagal:", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e){
                e.printStackTrace();
            }

        }
    }
}
