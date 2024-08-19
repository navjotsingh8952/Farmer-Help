package com.projects.farmerhelp.retrofit;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static Retrofit getRetrofitInstance(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public static WeatherApiService getWeatherApiService() {
        return getRetrofitInstance("https://api.weatherapi.com/v1/").create(WeatherApiService.class);
    }

    public static IotApiService getIotApiService() {
        return getRetrofitInstance("https://codingprojects.help/").create(IotApiService.class);
    }
}

