package com.abhijeet20.wetherapp

import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import android.widget.SearchView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.abhijeet20.wetherapp.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//d78f589e72ebd5599ab6567c38a9a858
class MainActivity : AppCompatActivity() {
    private val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        fetchWeatherData("Mumbai")
        searchCity()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


    private fun searchCity() {
        val searchView = binding.searchView
        searchView.setOnQueryTextListener(object :SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (query != null) {
                    fetchWeatherData(query)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return true
            }

        })
    }

    private fun fetchWeatherData(cityName:String) {
        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .build().create(APIinterface::class.java)
        val response =
            retrofit.getWeatherData(cityName, "d78f589e72ebd5599ab6567c38a9a858", "metric")
        response.enqueue(object : Callback<weatherapp?> {
            override fun onResponse(
                call: Call<weatherapp?>,
                response: Response<weatherapp?>
            ) {
            val responseBody = response.body()
                if (response.isSuccessful && responseBody != null) {
                    val temperature = responseBody.main.temp.toString()
                    changeImageAccordingToWeatherCondition(condition = responseBody.weather[0].main)
                    //Log.d("TAG", "onResponse: $temperature")
                    binding.temperature.text = "$temperature °C"
                    val maximum = responseBody.main.temp_max.toString()
                    val minimum = responseBody.main.temp_min.toString()
                    val windspeed = responseBody.wind.speed.toString()
                    binding.maximum.text = "Max temp: $temperature °C"
                    binding.minimum.text = "Min temp: $temperature °C"
                    val humidity = responseBody.main.humidity.toString()
                    binding.humidity.text = "$humidity %"
                    binding.city.text = responseBody.name
                    binding.condition.text = responseBody.weather[0].main
                    binding.windspeed.text = "$windspeed m/s"
                    val sea = responseBody.main.pressure.toString()
                    binding.sea.text = "$sea hPa"
                    binding.weather.text = responseBody.weather[0].description
                    binding.date.text = date()
                    binding.sunrise.text = time(responseBody.sys.sunrise.toLong())
                    binding.sunset.text = time(responseBody.sys.sunset.toLong())
                    //binding.day.text = responseBody.dt_txt.toString()
                    binding.day.text = dayName(System.currentTimeMillis())

                    binding.lottieAnimationView.setAnimation(when(responseBody.weather[0].main){
                        "Sunny", "Clear" -> R.raw.sun
                        "Clouds", "Mist", "Haze", "Fog" -> R.raw.cloud
                        "Rain", "Drizzle", "Thunderstorm" -> R.raw.rain
                        "Snow" -> R.raw.snow
                        else -> R.raw.sun // Default animation
                    })
                    binding.lottieAnimationView.playAnimation()





                }
            }

            private fun changeImageAccordingToWeatherCondition(condition: String) {
                when(condition) {
                    "Sunny", "Clear" -> {
                        binding.root.setBackgroundResource(R.drawable.sunny_background)
                        binding.lottieAnimationView.setAnimation(R.raw.sun)
                    }
                    "Clouds", "Mist", "Haze", "Fog" -> {
                        binding.root.setBackgroundResource(R.drawable.colud_background)
                        binding.lottieAnimationView.setAnimation(R.raw.cloud)
                    }
                    "Rain", "Drizzle", "Thunderstorm" -> {
                        binding.root.setBackgroundResource(R.drawable.rain_background)
                        binding.lottieAnimationView.setAnimation(R.raw.rain)
                    }
                    "Snow" -> {
                        binding.root.setBackgroundResource(R.drawable.snow_background)
                        binding.lottieAnimationView.setAnimation(R.raw.snow)
                    }
                    else -> {
                        binding.root.setBackgroundResource(R.drawable.sunny_background)
                        binding.lottieAnimationView.setAnimation(R.raw.sun)
                    }
                }
            }


            override fun onFailure(
                call: Call<weatherapp?>,
                t: Throwable
            ) {

            }

        })
    }
    fun dayName(timestamp: Long): String{
        val sdf = SimpleDateFormat("EEEE", Locale.getDefault())
        return sdf.format((Date()))
    }

    fun date(): String{
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        return sdf.format((Date()))
    }

    fun time(timestamp: Long): String{
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format((Date(timestamp*1000)))
    }

}