package com.weatherappproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.weatherappproject.databinding.ActivityMainBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomeFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private TextView temperatureText, cityNameText, humidityText, windText, feelslike, week1, week2, week3, tempT1, tempT2, tempT3, maxTemp1, maxTemp2, maxTemp3, minTemp1, minTemp2, minTemp3, PSR1, PSR2, PSR3;
    private ImageView weatherIcon, wIcon1, wIcon2, wIcon3;
    private Button refreshButton;
    private static final String API_KEY = "YOUR_OPENWEATHERMAP_API_KEY";

    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment HomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false);
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        temperatureText = view.findViewById(R.id.temperatureText);
        cityNameText = view.findViewById(R.id.cityText);
        feelslike = view.findViewById(R.id.feelslikeText);
        humidityText = view.findViewById(R.id.humidityText);
        windText = view.findViewById(R.id.windText);
        weatherIcon = view.findViewById(R.id.weatherIcon);
        refreshButton = view.findViewById(R.id.fetchWeatherButton);

        week1 = view.findViewById(R.id.weekText1);
        week2 = view.findViewById(R.id.weekText2);
        week3 = view.findViewById(R.id.weekText3);
        wIcon1 = view.findViewById(R.id.wIcon1);
        wIcon2 = view.findViewById(R.id.wIcon2);
        wIcon3 = view.findViewById(R.id.wIcon3);
        tempT1 = view.findViewById(R.id.tempText1);
        tempT2 = view.findViewById(R.id.tempText2);
        tempT3 = view.findViewById(R.id.tempText3);
        maxTemp1 = view.findViewById(R.id.fore_maxTempText1);
        maxTemp2 = view.findViewById(R.id.fore_maxTempText2);
        maxTemp3 = view.findViewById(R.id.fore_maxTempText3);
        minTemp1 = view.findViewById(R.id.fore_minTempText1);
        minTemp2 = view.findViewById(R.id.fore_minTempText2);
        minTemp3 = view.findViewById(R.id.fore_minTempText3);
        PSR1 = view.findViewById(R.id.fore_PSRText1);
        PSR2 = view.findViewById(R.id.fore_PSRText2);
        PSR3 = view.findViewById(R.id.fore_PSRText3);


        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FetchWeatherData("HongKong");
                FetchForecastWeatherData();
            }
        });
        FetchWeatherData("HongKong");
        FetchForecastWeatherData();
    }

    private void FetchForecastWeatherData() {
        String url = "https://data.weather.gov.hk/weatherAPI/opendata/weather.php?dataType=fnd&lang=en";
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() ->
        {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).build();
            try {
                Response response = client.newCall(request).execute();
                String result = response.body().string();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> updateUI2(result));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void updateUI2(String result) {
        if (result != null) {
            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONArray weatherForecast = jsonObject.getJSONArray("weatherForecast");

                JSONObject day1 = weatherForecast.getJSONObject(0);
                int maxTempD1 = day1.getJSONObject("forecastMaxtemp").getInt("value");
                int minTempD1 = day1.getJSONObject("forecastMintemp").getInt("value");
                int tempTD1 = (maxTempD1+minTempD1)/2;
                String psrD1 = day1.getString("PSR");
                int icon1 = day1.getInt("ForecastIcon");
                String resourceName1 = "ic_" + icon1;
                int resId1 = getResources().getIdentifier(resourceName1, "drawable", getActivity().getPackageName());
                week1.setText(day1.getString("week"));
                wIcon1.setImageResource(resId1);
                tempT1.setText(String.format("%d°C", tempTD1));
                maxTemp1.setText(String.format("Max: %d°C", maxTempD1));
                minTemp1.setText(String.format("Min: %d°C", minTempD1));
                PSR1.setText(String.format("PSR: %s", psrD1));


                JSONObject day2 = weatherForecast.getJSONObject(1);
                int maxTempD2 = day2.getJSONObject("forecastMaxtemp").getInt("value");
                int minTempD2 = day2.getJSONObject("forecastMintemp").getInt("value");
                int tempTD2 = (maxTempD2+minTempD2)/2;
                String psrD2 = day2.getString("PSR");
                int icon2 = day2.getInt("ForecastIcon");
                String resourceName2 = "ic_" + icon2;
                int resId2 = getResources().getIdentifier(resourceName2, "drawable", getActivity().getPackageName());
                week2.setText(day2.getString("week"));
                wIcon2.setImageResource(resId2);
                tempT2.setText(String.format("%d°C", tempTD2));
                maxTemp2.setText(String.format("Max: %d°C", maxTempD2));
                minTemp2.setText(String.format("Min: %d°C", minTempD2));
                PSR2.setText(String.format("PSR: %s", psrD2));


                JSONObject day3 = weatherForecast.getJSONObject(2);
                int maxTempD3 = day3.getJSONObject("forecastMaxtemp").getInt("value");
                int minTempD3 = day3.getJSONObject("forecastMintemp").getInt("value");
                int tempTD3 = (maxTempD3+minTempD3)/2;
                String psrD3 = day3.getString("PSR");
                int icon3 = day3.getInt("ForecastIcon");
                String resourceName3 = "ic_" + icon3;
                int resId3 = getResources().getIdentifier(resourceName3, "drawable", getActivity().getPackageName());
                week3.setText(day3.getString("week"));
                wIcon3.setImageResource(resId3);
                tempT3.setText(String.format("%d°C", tempTD3));
                maxTemp3.setText(String.format("Max: %d°C", maxTempD3));
                minTemp3.setText(String.format("Min: %d°C", minTempD3));
                PSR3.setText(String.format("PSR: %s", psrD3));

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void FetchWeatherData(String cityName) {
        String url = "https:api.openweathermap.org/data/2.5/weather?q="+cityName + "&appid="+ API_KEY + "&units=metric";
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() ->
        {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).build();
            try {
                Response response = client.newCall(request).execute();
                String result = response.body().string();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> updateUI(result));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void updateUI(String result) {
        if (result != null) {
            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONObject main = jsonObject.getJSONObject("main");
                double temperature = main.getDouble("temp");
                double feels = main.getDouble("feels_like");
                double humidity = main.getDouble("humidity");
                double windSpeed = jsonObject.getJSONObject("wind").getDouble("speed");

                String iconCode = jsonObject.getJSONArray("weather").getJSONObject(0).getString("icon");
                String resourceName = "ic_" + iconCode;
                int resId = getResources().getIdentifier(resourceName, "drawable", getActivity().getPackageName());
                weatherIcon.setImageResource(resId);

                cityNameText.setText(jsonObject.getString("name"));
                temperatureText.setText(String.format("%.0f°C", temperature));
                feelslike.setText(String.format("%.1f°C", feels));
                humidityText.setText(String.format("%.0f%%", humidity));
                windText.setText(String.format("%.0f km/h", windSpeed));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}