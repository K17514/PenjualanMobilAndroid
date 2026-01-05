package com.example.penjualanmobilapk;

import android.app.DatePickerDialog;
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
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class LaporanKreditActivity extends AppCompatActivity {
    Spinner spinnerPeriode;
    EditText etTanggal;
    ListView listLaporan;
    ArrayList<String> listData = new ArrayList<>();
    private String URL_LAPOR;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.laporanjualkredit);
        String baseUrl = getResources().getString(R.string.base_url);
        URL_LAPOR = baseUrl + "LaporanKredit.php";
        spinnerPeriode = findViewById(R.id.spinnerpilihan);
        etTanggal = findViewById(R.id.edittanggal);
        listLaporan = findViewById(R.id.listbayarcash);

        String[] periode = {"Bulanan", "Tahunan"};
        Typeface typeface = ResourcesCompat.getFont(this, R.font.poppins_semibold);
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,periode){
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

        spinnerPeriode.setAdapter(adapter);

        etTanggal.setOnClickListener(v -> showDatePicker());
        spinnerPeriode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadData(); // Fixed: Added parentheses
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        String selectedPeriode = spinnerPeriode.getSelectedItem().toString();

        DatePickerDialog dialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                if (selectedPeriode.equals("Tahunan")) {
                    etTanggal.setText(String.valueOf(year));
                } else {
                    String tanggal = year + "-" + String.format("%02d", (month + 1));
                    etTanggal.setText(tanggal);
                }
                loadData();
            }
        }, year, month, 1); // Fixed: Used proper DatePickerDialog constructor

        try {
            int dayId = getResources().getIdentifier("day", "id", "android");
            int monthId = getResources().getIdentifier("month", "id", "android");
            if (selectedPeriode.equals("Tahunan")) {
                if (dialog.getDatePicker().findViewById(dayId) != null)
                    dialog.getDatePicker().findViewById(dayId).setVisibility(View.GONE);
                if (dialog.getDatePicker().findViewById(monthId) != null)
                    dialog.getDatePicker().findViewById(monthId).setVisibility(View.GONE);
            } else {
                if (dialog.getDatePicker().findViewById(dayId) != null)
                    dialog.getDatePicker().findViewById(dayId).setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e("DatePicker", "Gagal menyembunyikan field: " + e.getMessage());
        }
        dialog.show();
    }

    private void loadData() {
        String periode = spinnerPeriode.getSelectedItem().toString().equals("Tahunan") ? "tahun" : "bulan";
        String tanggal = etTanggal.getText().toString().trim();
        if (tanggal.isEmpty()) return;

        String url = URL_LAPOR + "?periode=" + periode + "&tanggal=" + tanggal;
        StringRequest req = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONArray arr = new JSONArray(response);
                listData.clear();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    // Fixed: Added = and proper string concatenation
                    String tampil = "Kode Kredit: " + obj.getString("kode_kredit") +
                            "\nPembeli: " + obj.getString("nama_pembeli") +
                            "\nMobil: " + obj.getString("merk") + " " + obj.getString("type") +
                            "\nTanggal: " + obj.getString("tanggal_kredit") +
                            "\nJumlah: " + obj.getString("totalcicil")+
                            "\n\n-ˋˏ✄┈┈┈┈┈┈┈┈┈┈\n";
                    listData.add(tampil);
                }

                // Custom ArrayAdapter with white text color
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listData) {
                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        View view = super.getView(position, convertView, parent);
                        TextView textView = (TextView) view.findViewById(android.R.id.text1);
                        textView.setTextColor(getResources().getColor(android.R.color.white));
                        return view;
                    }
                };
                listLaporan.setAdapter(adapter);
            } catch (Exception e) {
                Log.e("JSONError", e.getMessage());
                Toast.makeText(this, "Gagal memproses data!", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Toast.makeText(this, "Gagal Memuat Data", Toast.LENGTH_SHORT).show();
            Log.e("VolleyError", error.getMessage());
        });
        Volley.newRequestQueue(this).add(req);
    }
}