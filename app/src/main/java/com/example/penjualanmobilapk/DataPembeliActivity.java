package com.example.penjualanmobilapk;

import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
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
import java.util.ArrayList;

public class DataPembeliActivity extends AppCompatActivity {
    Button btnTambah;
    ListView listView;
    ArrayList<String> itemList;
    ArrayList <String> idList;
    ArrayAdapter adapter;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_pembeli);
        btnTambah = findViewById(R.id.tomboltambah);
        listView = findViewById(R.id.listpembeli);
        itemList = new ArrayList<>();
        idList = new ArrayList<>();
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, itemList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text = (TextView) view.findViewById(android.R.id.text1);
                text.setTextColor(Color.WHITE);
                return view;
            }
        };
        listView.setAdapter(adapter);

        btnTambah.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DataPembeliActivity.this, TambahDataPembeliActivity.class);
                startActivity(intent);
            }
        });

        new TampilData().execute();
        listView.setOnItemClickListener((parent, view, position, id) -> {
            showOptionDialog(position);
        });

    }

    private class TampilData extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            StringBuilder result = new StringBuilder();
            try {
                String baseUrl = getResources().getString(R.string.base_url);
                URL url = new URL(baseUrl + "Tampilpembeli.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return result.toString();
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONArray jsonArray = new JSONArray(result);
                itemList.clear();
                idList.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    String id = obj.getString("ktp");
                    String nama = obj.getString("nama_pembeli");
                    String alamat = obj.getString("alamat_pembeli");
                    String telp = obj.getString("telp_pembeli");

                    idList.add(id);
                    itemList.add("No KTP - \t" + id +
                            "\nNama - \t" + nama +
                            "\nAlamat - \t" + alamat +
                            "\nNo HP - \t" + telp +
                            "\n\n-ˋˏ✄┈┈┈┈┈┈┈┈┈┈\n");
                }
                adapter.notifyDataSetChanged();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void showOptionDialog(int position) {
        AlertDialog.Builder builder= new AlertDialog.Builder(this);
        builder.setTitle("Pilihan Aksi")
                .setItems(new CharSequence[]{"Detail","Edit","Hapus"},(dialog, which) -> {
                    switch(which) {
                        case 0:
                            showDetail(position);
                            break;
                        case 1:
                            editItem(position);
                            break;
                        case 2:
                            confirmDelete(position);
                            break;
                    }});
        builder.show();
    }
    private void showDetail(int position){
        String detail=itemList.get(position);
        new AlertDialog.Builder(this).setTitle("Detail Pembeli").setMessage(detail)
                .setPositiveButton("OK",null).show();
    }
    private static final int REQUEST_EDIT=1;
    private void editItem(int position){
        Toast.makeText(this, "Edit: "+itemList.get(position),Toast.LENGTH_SHORT).show();
        Intent intent=new Intent(DataPembeliActivity.this,EditPembeliActivity.class);
        intent.putExtra("ktp",idList.get(position));
        String [] lines=itemList.get(position).split("\n");
        intent.putExtra("nama_pembeli",lines[1].replace("Nama - \t","").trim());
        intent.putExtra("alamat_pembeli",lines[2].replace("Alamat - \t","").trim());
        intent.putExtra("telp_pembeli",lines[3].replace("No HP - \t","").trim());
        startActivityForResult(intent,REQUEST_EDIT);
    }
    @Override
    protected void onActivityResult(int requestCode,int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==REQUEST_EDIT && resultCode==RESULT_OK){
            new DataPembeliActivity.TampilData().execute();
        }
    }
    private void confirmDelete(int position){
        new AlertDialog.Builder(this).setTitle("Konfirmasi Hapus").setMessage("Apakah Anda yakin untuk menghapus data ini?")
                .setPositiveButton("HAPUS",(dialog, which) -> deleteItem(position))
                .setNegativeButton("BATAL", null).show();
    }
    private void deleteItem(int position){
        String id=idList.get(position);
        new DataPembeliActivity.HapusDataPembeli().execute(id, String.valueOf(position));
    }
    private class HapusDataPembeli extends AsyncTask<String,Void,String>{
        int positionToDelete;
        @Override
        protected String doInBackground(String... params){
            String id=params[0];
            positionToDelete=Integer.parseInt(params[1]);
            try{
                String baseUrl = getResources().getString(R.string.base_url);
                URL url = new URL(baseUrl + "hapuspembeli.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os=conn.getOutputStream();
                BufferedWriter writer=new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                String postData="ktp="+ URLEncoder.encode(id,"UTF-8");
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
                if(status==1){
                    itemList.remove(positionToDelete);
                    idList.remove(positionToDelete);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(DataPembeliActivity.this,"Berhasil dihapus", Toast.LENGTH_SHORT).show();
                }else{
                    Toast.makeText(DataPembeliActivity.this,"Gagal Menghapus", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e){
                e.printStackTrace();
            }

        }
    }
}
