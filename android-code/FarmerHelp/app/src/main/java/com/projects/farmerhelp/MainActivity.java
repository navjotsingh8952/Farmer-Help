package com.projects.farmerhelp;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.projects.farmerhelp.models.DataModifiedModel;
import com.projects.farmerhelp.models.ResponseModel;
import com.projects.farmerhelp.models.WeatherResponse;
import com.projects.farmerhelp.retrofit.IotApiService;
import com.projects.farmerhelp.retrofit.RetrofitClient;
import com.projects.farmerhelp.retrofit.WeatherApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private FusedLocationProviderClient fusedLocationClient;

    private static final String API_KEY = "a7ff49fdd94c43a2a0c55852241407";
    private static final String TAG = "WeatherAPI";

    private TextView tvWeatherLocationName;
    private TextView tvWeatherTemperature;
    private final Context context = MainActivity.this;
    TextView tvTemperature;
    TextView tvMoisture;
    TextView tvHumidity;
    TextView tvPh;
    TextView tvBird;
    TextView tvThresholdTemperature;
    TextView tvThresholdMoisture;
    TextView tvThresholdHumidity;
    SeekBar seekBarThresholdTemperature;
    SeekBar seekBarThresholdMoisture;
    SeekBar seekBarThresholdHumidity;
    TextView tvLastUpdateTime;
    ImageView ivBird;
    private String lastUpdateTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initialization();
        listeners();
        getDataFromServer(true);
        getLastKnownLocation();
    }

    private void listeners() {
        seekBarThresholdTemperature.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int i = seekBar.getProgress();
                tvThresholdTemperature.setText(i + " °C");
                sendDataToServer(3, String.valueOf(i));
            }
        });
        seekBarThresholdHumidity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int i = seekBar.getProgress();
                tvThresholdHumidity.setText(i + " %");
                sendDataToServer(5, String.valueOf(i));
            }
        });
        seekBarThresholdMoisture.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int i = seekBar.getProgress();

                tvThresholdMoisture.setText(i + " %");
                sendDataToServer(7, String.valueOf(i));
            }
        });

        tvTemperature.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getDataFromServer(2);
            }
        });
        tvMoisture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getDataFromServer(6);
            }
        });
        tvHumidity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getDataFromServer(4);
            }
        });
        tvPh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getDataFromServer(8);
            }
        });

    }

    private void initialization() {
        seekBarThresholdMoisture = findViewById(R.id.seekBarThresholdMoisture);
        seekBarThresholdTemperature = findViewById(R.id.seekBarThresholdTemperature);
        seekBarThresholdHumidity = findViewById(R.id.seekBarThresholdHumidity);
        tvThresholdTemperature = findViewById(R.id.tvThresholdTemperature);
        tvThresholdMoisture = findViewById(R.id.tvThresholdMoisture);
        tvThresholdHumidity = findViewById(R.id.tvThresholdHumidity);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvMoisture = findViewById(R.id.tvMoisture);
        tvLastUpdateTime = findViewById(R.id.tvLastUpdateTime);
        tvPh = findViewById(R.id.tvPh);
        tvBird = findViewById(R.id.tvBird);
        ivBird = findViewById(R.id.ivBird);

        tvWeatherLocationName = findViewById(R.id.tvWeatherLocationName);
        tvWeatherTemperature = findViewById(R.id.tvWeatherTemperature);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        lastUpdateTime = getString(R.string.last_update_time);
    }

    private void getLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
            return;
        }
        fusedLocationClient.getLastLocation().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                Location location = task.getResult();
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                // Use the latitude and longitude here
                System.out.println("Latitude: " + latitude);
                System.out.println("Longitude: " + longitude);

                getWeatherData(latitude + "," + longitude);
            } else {
                // Handle location not available
                System.out.println("Location not available");
            }
        });
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // Permission granted
            getLastKnownLocation();
        }
    }

    private void getWeatherData(String location) {
        WeatherApiService weatherApiService = RetrofitClient.getWeatherApiService();
        Call<WeatherResponse> call = weatherApiService.getCurrentWeather(API_KEY, location, "no");

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful()) {
                    WeatherResponse weatherResponse = response.body();
                    if (weatherResponse != null) {
                        Log.d(TAG, "Location: " + weatherResponse.location.name);
                        Log.d(TAG, "Temperature: " + weatherResponse.current.temp_c + "°C");
                        tvWeatherLocationName.setText(weatherResponse.location.name);
                        tvWeatherTemperature.setText(weatherResponse.current.temp_c + " °C");
                    }
                } else {
                    Log.e(TAG, "Response Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                Log.e(TAG, "API Call Failed: " + t.getMessage());
            }
        });
    }

    private void sendDataToServer(int field, String data) {
        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<ResponseModel> call = iotApiService.set_fields(27, field, data);


        call.enqueue(new Callback<ResponseModel>() {
            @Override
            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
//                if (response.body() != null)
//                    Toast.makeText(context, "Data uploaded", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<ResponseModel> call, Throwable t) {

            }
        });
    }

    private void getDataFromServer(int field) {
        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<Integer> call = iotApiService.get_field(27, field);
        call.enqueue(new Callback<Integer>() {
            @Override
            public void onResponse(Call<Integer> call, Response<Integer> response) {
                if (response.body() != null)
                    set_data(field, response.body());

            }

            @Override
            public void onFailure(Call<Integer> call, Throwable t) {

            }
        });
    }


    private void set_data(int field, int value) {
        switch (field) {
            case 1:
                if (value != 0) {
                    tvBird.setTextColor(Color.parseColor("#DAA520"));
                    ivBird.setVisibility(View.VISIBLE);
                } else {
                    tvBird.setTextColor(Color.GRAY);
                    ivBird.setVisibility(View.GONE);

                }

                break;
            case 2:
                tvTemperature.setText(value + " °C");
                break;
            case 4:
                tvMoisture.setText(value + " %");
                break;
            case 6:
                tvHumidity.setText(value + " %");
                break;
            case 8:
                tvPh.setText(String.valueOf(value));
                break;
        }
    }

    private void getDataFromServer(boolean b) {

        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<DataModifiedModel> call = iotApiService.get_fields(27, "android");

        call.enqueue(new Callback<DataModifiedModel>() {
            @Override
            public void onResponse(Call<DataModifiedModel> call, Response<DataModifiedModel> response) {
                DataModifiedModel dataModel = response.body();
                if (dataModel != null) {
                    set_data(1, Integer.parseInt(dataModel.getField1().getValue()));
                    set_data(2, Integer.parseInt(dataModel.getField2().getValue()));
                    set_data(4, Integer.parseInt(dataModel.getField4().getValue()));
                    set_data(6, Integer.parseInt(dataModel.getField6().getValue()));
                    set_data(8, Integer.parseInt(dataModel.getField8().getValue()));
                    tvLastUpdateTime.setText(String.format(lastUpdateTime, dataModel.getField1().getLast_update_time()));
                    if (b) {

                        seekBarThresholdTemperature.setProgress(Integer.parseInt(dataModel.getField3().getValue()));
                        tvThresholdTemperature.setText(dataModel.getField3().getValue() + " °C");

                        seekBarThresholdHumidity.setProgress(Integer.parseInt(dataModel.getField5().getValue()));
                        tvThresholdHumidity.setText(dataModel.getField5().getValue() + " %");

                        seekBarThresholdMoisture.setProgress(Integer.parseInt(dataModel.getField7().getValue()));
                        tvThresholdMoisture.setText(dataModel.getField7().getValue() + " %");
                    }
                }
            }

            @Override
            public void onFailure(Call<DataModifiedModel> call, Throwable t) {

            }
        });
    }


    Handler handler = new Handler();
    Runnable runnable;
    int delay = 5000;

    @Override
    protected void onResume() {
        handler.postDelayed(runnable = new Runnable() {
            public void run() {
                handler.postDelayed(runnable, delay);
                getDataFromServer(false);
            }
        }, delay);
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable); //stop handler when activity not visible super.onPause();
    }
}