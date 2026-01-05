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

public class EditPaketKreditActivity extends AppCompatActivity {
    EditText etDepe, etTenor, etBunga;
    Button btnUpdate, btnBatal;
    String kodePaket;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_paket_kredit);
        etDepe=findViewById(R.id.editdp);
        etTenor=findViewById(R.id.edittenor);
        etBunga=findViewById(R.id.editbunga);
        btnUpdate=findViewById(R.id.btnUpdate);
        btnBatal=findViewById(R.id.btnBatal);

        Intent intent= getIntent();
        kodePaket=intent.getStringExtra("kode_paket");
        etDepe.setText(intent.getStringExtra("uang_muka"));
        etTenor.setText(intent.getStringExtra("tenor"));
        etBunga.setText(intent.getStringExtra("bunga_cicilan"));

        btnUpdate.setOnClickListener(v ->
        {
            String depe=etDepe.getText().toString().trim();
            String tenor=etTenor.getText().toString().trim();
            String bunga=etBunga.getText().toString().trim();
            if(depe.isEmpty() || tenor.isEmpty() || bunga.isEmpty()){
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            }
            else {
                new EditPaketKreditActivity.UpdateData().execute(kodePaket,depe,tenor,bunga);
            }

        });
        btnBatal.setOnClickListener(v -> finish());
    }
    private class UpdateData extends AsyncTask<String,Void,String> {
        @Override
        protected String doInBackground(String... params){
            String id=params[0];
            String depe=params[1];
            String tenor=params[2];
            String bunga=params[3];

            try{
                String baseUrl = getResources().getString(R.string.base_url);
                URL url = new URL(baseUrl + "editpaket.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os=conn.getOutputStream();
                BufferedWriter writer=new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                String postData="kode_paket="+ URLEncoder.encode(id,"UTF-8")+
                        "&uang_muka="+ URLEncoder.encode(depe,"UTF-8")+
                        "&tenor="+ URLEncoder.encode(tenor,"UTF-8")+
                        "&bunga_cicilan="+ URLEncoder.encode(bunga,"UTF-8");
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
                    Toast.makeText(EditPaketKreditActivity.this,"Update berhasil", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }else{
                    Toast.makeText(EditPaketKreditActivity.this,"Update gagal:", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e){
                e.printStackTrace();
            }

        }
    }
}
