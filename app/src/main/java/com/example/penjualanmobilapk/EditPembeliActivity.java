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

public class EditPembeliActivity extends AppCompatActivity {
    EditText etNama, etAlamat, etNohp;
    Button btnUpdate, btnBatal;
    String KTP;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pembeli);
        etNama=findViewById(R.id.editnama);
        etAlamat=findViewById(R.id.editalamat);
        etNohp=findViewById(R.id.editnohp);
        btnUpdate=findViewById(R.id.btnUpdate);
        btnBatal=findViewById(R.id.btnBatal);

        Intent intent= getIntent();
        KTP=intent.getStringExtra("ktp");
        etNama.setText(intent.getStringExtra("nama_pembeli"));
        etAlamat.setText(intent.getStringExtra("alamat_pembeli"));
        etNohp.setText(intent.getStringExtra("telp_pembeli"));

        btnUpdate.setOnClickListener(v ->
        {
            String nama=etNama.getText().toString().trim();
            String alamat=etAlamat.getText().toString().trim();
            String nohp=etNohp.getText().toString().trim();
            if(nama.isEmpty() || alamat.isEmpty() || nohp.isEmpty()){
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            }
            else {
                new EditPembeliActivity.UpdateData().execute(KTP,nama,alamat,nohp);
            }

        });
        btnBatal.setOnClickListener(v -> finish());
    }
    private class UpdateData extends AsyncTask<String,Void,String> {
        @Override
        protected String doInBackground(String... params){
            String id=params[0];
            String nama=params[1];
            String alamat=params[2];
            String nohp=params[3];

            try{
                String baseUrl = getResources().getString(R.string.base_url);
                URL url = new URL(baseUrl + "editpembeli.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os=conn.getOutputStream();
                BufferedWriter writer=new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                String postData="ktp="+ URLEncoder.encode(id,"UTF-8")+
                        "&nama_pembeli="+ URLEncoder.encode(nama,"UTF-8")+
                        "&alamat_pembeli="+ URLEncoder.encode(alamat,"UTF-8")+
                        "&telp_pembeli="+ URLEncoder.encode(nohp,"UTF-8");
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
                    Toast.makeText(EditPembeliActivity.this,"Update berhasil", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }else{
                    Toast.makeText(EditPembeliActivity.this,"Update gagal:", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e){
                e.printStackTrace();
            }

        }
    }
}
