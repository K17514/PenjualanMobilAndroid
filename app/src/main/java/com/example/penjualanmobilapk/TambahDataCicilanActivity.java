package com.example.penjualanmobilapk;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class TambahDataCicilanActivity extends AppCompatActivity {
    EditText etKodeCicilan, etTanggal, etCicilanke, etJumlahCicilan, etsisaKe, etSisacicilann;
    Spinner spinnerKredit;
    Button btnSimpan;
    ArrayList<String> listKredit=new ArrayList<>();
    ArrayList<String> valKredit=new ArrayList<>();
    ArrayList<Integer> bayarKredit=new ArrayList<>();
    ArrayList<Integer> tenorList=new ArrayList<>();
    ArrayList<Integer> totalCicillist=new ArrayList<>();
    ArrayList<Integer> cicilankeList=new ArrayList<>();
    ArrayList<Integer> sisakeList=new ArrayList<>();
    ArrayList<Integer> sisahargaList=new ArrayList<>();

    private String URL_KREDIT;
    private String URL_TAMBAH;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_bayar_cicilan);
        String baseUrl = getResources().getString(R.string.base_url);
        URL_KREDIT = baseUrl + "Tampilkredithitung.php";
        URL_TAMBAH = baseUrl + "TambahCicilan.php";
        etKodeCicilan=findViewById(R.id.editkodecicilan);
        etTanggal=findViewById(R.id.edittanggal);
        etCicilanke=findViewById(R.id.editcicilke);
        etJumlahCicilan=findViewById(R.id.editbayar);
        etsisaKe=findViewById(R.id.editsisake);
        etSisacicilann=findViewById(R.id.editsisaharga);
        spinnerKredit=findViewById(R.id.spinnerkodekredit);
        btnSimpan=findViewById(R.id.tombolsimpan);

        loadKredit();
        etTanggal.setOnClickListener(v -> showDatePicker());
        spinnerKredit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                isiOtomatis(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        btnSimpan.setOnClickListener(v -> {
            String kodeCicilan=etKodeCicilan.getText().toString().trim();
            String tanggal=etTanggal.getText().toString().trim();
            if(kodeCicilan.isEmpty() || tanggal.isEmpty()){
                Toast.makeText(this, "Semua Data Wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            int pos=spinnerKredit.getSelectedItemPosition();
            String kodeKredit=valKredit.get(pos);
            String cicilKe=etCicilanke.getText().toString().trim();
            String jumlahCicilan=etJumlahCicilan.getText().toString().trim();
            String sisaKe=etsisaKe.getText().toString().trim();
            String sisaCicilan=etSisacicilann.getText().toString().trim();
            simpanData(kodeCicilan, kodeKredit, tanggal, cicilKe, jumlahCicilan, sisaKe, sisaCicilan);
        });
    }
    private void showDatePicker (){
        final Calendar calendar= Calendar.getInstance();
        int year=calendar.get(Calendar.YEAR);
        int month= calendar.get(Calendar.MONTH);
        int day=calendar.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog dialog=new DatePickerDialog(TambahDataCicilanActivity.this,
                (DatePicker view, int year1, int month1, int dayOfMonth)->{
                    String tanggal= year1+"-"+(month1+1)+"-"+dayOfMonth;
                    etTanggal.setText(tanggal);
                },
                year,month,day
        );
        dialog.show();
    }
    private void loadKredit(){
        StringRequest req=new StringRequest(Request.Method.GET,URL_KREDIT, response -> {
            try{
                JSONArray arr=new JSONArray(response);
                listKredit.clear();
                valKredit.clear();
                bayarKredit.clear();
                tenorList.clear();
                totalCicillist.clear();
                sisakeList.clear();
                sisahargaList.clear();
                cicilankeList.clear();
                for (int i=0;i<arr.length();i++){
                    JSONObject obj=arr.getJSONObject(i);
                    String kode= obj.getString("kode_kredit");
                    String ktp= obj.getString("ktp");
                    int bayar= obj.getInt("bayar_kredit");
                    int tenor= obj.getInt("tenor");
                    int total = obj.getInt("totalcicil");
                    int cicilanke= obj.getInt("cicilanke");
                    int sisake= obj.getInt("sisa_cicilan");
                    int sisaharga = obj.getInt("sisaharga");

                    listKredit.add(kode+"-"+ktp);
                    valKredit.add(kode);
                    bayarKredit.add(bayar);
                    tenorList.add(tenor);
                    totalCicillist.add(total);
                    cicilankeList.add(cicilanke);
                    sisakeList.add(sisake);
                    sisahargaList.add(sisaharga);
                }
                Typeface typeface = ResourcesCompat.getFont(this, R.font.poppins_semibold);
                ArrayAdapter<String> adapter=new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,listKredit){
                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        // For the selected item (after choosing)
                        View view = super.getView(position, convertView, parent);
                        TextView text = view.findViewById(android.R.id.text1);
                        text.setTextColor(Color.WHITE); // Make selected item text white
                        text.setTypeface(typeface);
                        return view;
                    }
                };
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerKredit.setAdapter(adapter);
            }catch (Exception e){
                e.printStackTrace();
            }
        },
                error -> Log.e("Volley", error.toString()));
        Volley.newRequestQueue(this).add(req);
    }
    private void isiOtomatis(int position){
        // Add bounds checking to prevent IndexOutOfBoundsException
        if (position >= 0 && position < listKredit.size()) {
            etCicilanke.setText(String.valueOf(cicilankeList.get(position)));
            etJumlahCicilan.setText(String.valueOf(bayarKredit.get(position)));
            etsisaKe.setText(String.valueOf(sisakeList.get(position)));
            etSisacicilann.setText(String.valueOf(sisahargaList.get(position)));
        } else {
            // Clear fields if position is invalid
            etCicilanke.setText("");
            etJumlahCicilan.setText("");
            etsisaKe.setText("");
            etSisacicilann.setText("");
        }
    }
    private void simpanData(final String kodeCicilan,final String kodeKredit, final  String tanggal, final String cicilanKe, final String jumlahCicilan, final String sisaKe, final String sisaCicilan){
        StringRequest stringRequest= new StringRequest(Request.Method.POST, URL_TAMBAH, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Toast.makeText(TambahDataCicilanActivity.this, response, Toast.LENGTH_SHORT).show();
                if (response.contains("Data berhasil ditambahkan")) {
                    startActivity(new Intent(TambahDataCicilanActivity.this, DataCicilanActivity.class));
                    finish();
                }
            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(TambahDataCicilanActivity.this, "Gagal Menyimpan Data", Toast.LENGTH_SHORT).show();
                        Log.e("Volley Error", error.toString());
                    }
                })
        {
            @Override
            protected Map<String, String> getParams(){
                Map<String, String> params=new HashMap<>();
                params.put("kode_cicilan",kodeCicilan);
                params.put("kode_kredit",kodeKredit);
                params.put("tanggal_cicilan",tanggal);
                params.put("cicilanke",cicilanKe);
                params.put("jumlah_cicilan",jumlahCicilan);
                params.put("sisa_cicilan",sisaKe);
                params.put("sisaharga",sisaCicilan);
                return params;
            }
        };
        RequestQueue requestQueue= Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}
