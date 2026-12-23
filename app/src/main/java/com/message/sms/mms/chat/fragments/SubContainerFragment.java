package com.message.sms.mms.chat.fragments;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.adsmanege.manegeView.BigNativeViewAds;
import com.message.sms.mms.chat.common.WeatherForecastGenerator;
import com.message.sms.mms.chat.models.WeatherHourlyUiModel;
import com.message.sms.mms.chat.models.WeatherUiModel;

import java.util.Calendar;
import java.util.List;

public class SubContainerFragment extends Fragment {
    private AppCompatTextView tvGreeting;
    private ViewGroup flNativeAd;
    private CardView cvWeather;
    private AppCompatImageView ivWeatherIcon;
    private AppCompatTextView tvWeatherTemp, tvWeatherCondition;
    private LinearLayout llWeatherHourly;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sub_container, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        updateGreetingAndDate();
        refreshWeatherCard();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateGreetingAndDate();
        refreshWeatherCard();
        loadAd();
    }

    @Override
    public void onDestroyView() {
        clearViewReferences();
        super.onDestroyView();
    }

    private void bindViews(View view) {
        tvGreeting = view.findViewById(R.id.tvGreeting);
        flNativeAd = view.findViewById(R.id.flNativeAd);

        cvWeather = view.findViewById(R.id.weatherCard);
        ivWeatherIcon = view.findViewById(R.id.ivWeatherIcon);
        tvWeatherTemp = view.findViewById(R.id.tvWeatherTemp);
        tvWeatherCondition = view.findViewById(R.id.tvWeatherCondition);
        llWeatherHourly = view.findViewById(R.id.llWeatherHourly);

    }

    private void clearViewReferences() {
        tvGreeting = null;
        flNativeAd = null;
        cvWeather = null;
        ivWeatherIcon = null;
        tvWeatherTemp = null;
        tvWeatherCondition = null;
        llWeatherHourly = null;
    }

    private void bindWeatherCard(@Nullable WeatherUiModel weather) {
        if (cvWeather == null || weather == null) {
            if (cvWeather != null) {
                cvWeather.setVisibility(GONE);
            }
            return;
        }

        cvWeather.setVisibility(VISIBLE);
        if (tvWeatherTemp != null) {
            tvWeatherTemp.setText(weather.temperature);
        }
        if (tvWeatherCondition != null) {
            tvWeatherCondition.setText(weather.condition);
        }
        if (ivWeatherIcon != null) {
            ivWeatherIcon.setImageResource(weather.iconRes);
        }
        bindHourlyForecast(weather.hourlyForecast);
    }

    private void refreshWeatherCard() {
        bindWeatherCard(WeatherForecastGenerator.generate());
    }

    private void bindHourlyForecast(@NonNull List<WeatherHourlyUiModel> hourlyForecast) {
        if (llWeatherHourly == null || getContext() == null) {
            return;
        }
        llWeatherHourly.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (WeatherHourlyUiModel hour : hourlyForecast) {
            View itemView = inflater.inflate(R.layout.item_weather_hourly, llWeatherHourly, false);
            AppCompatTextView tvHourlyTime = itemView.findViewById(R.id.tvHourlyTime);
            AppCompatImageView ivHourlyIcon = itemView.findViewById(R.id.ivHourlyIcon);
            AppCompatTextView tvHourlyTemp = itemView.findViewById(R.id.tvHourlyTemp);
            if (tvHourlyTime != null) {
                tvHourlyTime.setText(hour.timeLabel);
            }
            if (ivHourlyIcon != null) {
                ivHourlyIcon.setImageResource(hour.iconRes);
            }
            if (tvHourlyTemp != null) {
                tvHourlyTemp.setText(hour.temperature);
            }
            llWeatherHourly.addView(itemView);
        }
    }

    private void updateGreetingAndDate() {
        if (tvGreeting == null) {
            return;
        }
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12) {
            greeting = "Good Morning";
        } else if (hour < 17) {
            greeting = "Good Afternoon";
        } else if (hour < 21) {
            greeting = "Good Evening";
        } else {
            greeting = "Good Night";
        }
        tvGreeting.setText(greeting);
    }

    /** The ad is requested the first time this page is on screen, not while it is still off screen in the pager. */
    private void loadAd() {
        if (flNativeAd == null || flNativeAd.getChildCount() > 0) {
            return;
        }
        BigNativeViewAds ad = new BigNativeViewAds(requireActivity());
        flNativeAd.addView(ad);
        // same width as the weather card: no side margin on the shimmer, the ad holder or the ad put in it later
        clearSideMargins(ad.findViewById(R.id.reso__linear_full));
        ViewGroup adContent = ad.findViewById(R.id.reso__linear_Native_big);
        clearSideMargins(adContent);
        for (int i = 0; i < adContent.getChildCount(); i++) {
            clearSideMargins(adContent.getChildAt(i));
        }
        adContent.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View child) {
                clearSideMargins(child);
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
            }
        });
        // as tall as its content, not the fixed height (same as the ad on the home page)
        ViewGroup.LayoutParams params = adContent.getLayoutParams();
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        adContent.setLayoutParams(params);
    }

    private static void clearSideMargins(View view) {
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        params.setMargins(0, params.topMargin, 0, params.bottomMargin);
        params.setMarginStart(0);
        params.setMarginEnd(0);
        view.setLayoutParams(params);
    }
}
