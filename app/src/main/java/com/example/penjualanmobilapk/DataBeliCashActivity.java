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

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;

public class DataBeliCashActivity extends AppCompatActivity {
    Button btnTambah;
    ListView listView;
    ArrayList<String> itemList;
    ArrayList <String> idList;
    ArrayAdapter adapter;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_bayar_cash);
        btnTambah = findViewById(R.id.tomboltambah);
        listView = findViewById(R.id.listbayarcash);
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
                Intent intent = new Intent(DataBeliCashActivity.this, TambahDataBeliCashActivity.class);
                startActivity(intent);
            }
        });
        new TampilData().execute();
    }
    private class TampilData extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            StringBuilder result = new StringBuilder();
            try {
                String baseUrl = getResources().getString(R.string.base_url);
                URL url = new URL(baseUrl + "Tampilcash.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String line;
                while ((line= reader.readLine())!=null){
                    result.append(line);
                }
                reader.close();
                conn.disconnect();
            } catch (Exception e){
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

                for(int i=0; i<jsonArray.length(); i++){
                    JSONObject obj= jsonArray.getJSONObject(i);
                    String id= obj.getString("kode_cash");
                    String ktp= obj.getString("ktp");
                    String mobil= obj.getString("kode_mobil");
                    String  tanggal= obj.getString("cash_tgl");
                    int bayar= obj.getInt("cash_bayar");


                    idList.add(id);
                    itemList.add("Kode - \t"+id+
                            "\n KTP - \t"+ktp+
                            "\nKode Mobil - \t"+mobil+
                            "\nTanggal - \t"+tanggal+
                            "\nBayar - \t"+bayar+
                            "\n\n-ˋˏ✄┈┈┈┈┈┈┈┈┈┈\n");
                }
                adapter.notifyDataSetChanged();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
}
