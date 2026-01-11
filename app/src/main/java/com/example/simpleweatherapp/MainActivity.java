package com.example.simpleweatherapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    EditText cityInput;
    Button getWeatherBtn;
    TextView weatherResult;

//API KEY removed before commiting to github
    private static final String API_KEY = "API KEY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cityInput = findViewById(R.id.cityInput);
        getWeatherBtn = findViewById(R.id.getWeatherBtn);
        weatherResult = findViewById(R.id.weatherResult);

        getWeatherBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String city = cityInput.getText().toString().trim();

                if (city.isEmpty()) {
                    Toast.makeText(peekAvailableContext().getApplicationContext(),
                            "Please enter a city name",
                            Toast.LENGTH_SHORT).show();
                } else {
                    fetchWeather(city);
                }
            }
        });
    }

    private void fetchWeather(String city) {

        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&units=metric&appid=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(peekAvailableContext().getApplicationContext());

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            String cityName = jsonObject.getString("name");
                            JSONObject main = jsonObject.getJSONObject("main");
                            double temp = main.getDouble("temp");
                            int humidity = main.getInt("humidity");

                            JSONObject weather = jsonObject
                                    .getJSONArray("weather")
                                    .getJSONObject(0);

                            String description = weather.getString("description");

                            weatherResult.setText(
                                    "City: " + cityName +
                                            "\nTemperature: " + temp + "°C" +
                                            "\nHumidity: " + humidity + "%" +
                                            "\nCondition: " + description
                            );

                        } catch (Exception e) {
                            Toast.makeText(peekAvailableContext(),
                                    "Error parsing data",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(peekAvailableContext(),
                                "City not found or network error",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );

        queue.add(request);
    }
}