package com.example.luxevistaresort;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import android.app.NotificationChannel;
import android.app.NotificationManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    private CardView cardViewProfile;
    private CardView cardViewRooms;
    private CardView cardViewServices;
    private CardView cardViewMyBookings;

    private ViewPager2 imageSlider;
    private ImageSliderAdapter sliderAdapter;
    private List<Integer> sliderImages;
    private TextView textViewOffers;
    private TextView textViewAttractions;

    public static String loggedInUserEmail = null;
    private int currentPage = 0;
    private Timer timer;
    final long DELAY_MS = 3000;
    final long PERIOD_MS = 3000;

    private final Handler sliderHandler = new Handler(Looper.getMainLooper());
    private Runnable sliderRunnable;

    // Notification Channel ID
    private static final String CHANNEL_ID = "hotel_notifications";
    private static int notificationId = 0;

    // Data for offers and attractions
    private List<String> offersList;
    private List<String> attractionsList;

    private static final String POST_NOTIFICATIONS = Manifest.permission.POST_NOTIFICATIONS;
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    // Permission granted, you can now post notifications
                    sendNotification("Welcome to LuxeVista!", "Check out our exclusive offers and nearby attractions.");
                } else {
                    // Permission denied, handle accordingly (e.g., show a message to the user)
                    Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        cardViewProfile = findViewById(R.id.cardViewProfile);
        cardViewRooms = findViewById(R.id.cardViewRooms);
        cardViewServices = findViewById(R.id.cardViewServices);
        cardViewMyBookings = findViewById(R.id.cardViewMyBookings);

        imageSlider = findViewById(R.id.imageSlider);
        textViewOffers = findViewById(R.id.textViewOffers);
        textViewAttractions = findViewById(R.id.textViewAttractions);

        // Initialize image slider
        sliderImages = new ArrayList<>();
        sliderImages.add(R.drawable.resort_banner);
        sliderImages.add(R.drawable.slider_image2);
        sliderImages.add(R.drawable.slider_image1);

        sliderAdapter = new ImageSliderAdapter(this, sliderImages);
        imageSlider.setAdapter(sliderAdapter);
        setupSliderRunnable();


        initializeOffersAndAttractions();
        displayOffersAndAttractions();


        createNotificationChannel();


        requestNotificationPermissionAndSend();


        cardViewRooms.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RoomListActivity.class);
            startActivity(intent);
        });
        cardViewServices.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ServiceListActivity.class);
            startActivity(intent);
        });
        cardViewMyBookings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MyBookingsActivity.class);
            startActivity(intent);
        });
        cardViewProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    private void requestNotificationPermissionAndSend() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                // Permission is already granted
                sendNotification("Welcome to LuxeVista!", "Check out our exclusive offers and nearby attractions.");
            } else if (shouldShowRequestPermissionRationale(POST_NOTIFICATIONS)) {
                // Explain to the user why the permission is needed (optional)
                Toast.makeText(this, "Notifications are needed to keep you updated", Toast.LENGTH_SHORT).show();
                requestPermissionLauncher.launch(POST_NOTIFICATIONS);
            } else {
                // Request the permission
                requestPermissionLauncher.launch(POST_NOTIFICATIONS);
            }
        } else {

            sendNotification("Welcome to LuxeVista!", "Check out our exclusive offers and nearby attractions.");
        }
    }

    private void initializeOffersAndAttractions() {
        offersList = new ArrayList<>();
        offersList.add("Enjoy 20% off on all room bookings this summer!");
        offersList.add("Special discounts on spa packages.");

        attractionsList = new ArrayList<>();
        attractionsList.add("Visit the nearby National Park (1 hour drive).");
        attractionsList.add("Explore the local waterfalls and hiking trails.");
    }

    private void displayOffersAndAttractions() {
        StringBuilder offersText = new StringBuilder();
        for (String offer : offersList) {
            offersText.append(offer).append("\n");
        }
        textViewOffers.setText(offersText.toString());

        StringBuilder attractionsText = new StringBuilder();
        for (String attraction : attractionsList) {
            attractionsText.append(attraction).append("\n");
        }
        textViewAttractions.setText(attractionsText.toString());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Hotel Notifications";
            String description = "Channel for hotel events, discounts, and service updates";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void sendNotification(String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        if (ActivityCompat.checkSelfPermission(this, POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted, exit the method
            Log.e("Notification", "Permission not granted");
            return;
        }
        notificationManager.notify(notificationId++, builder.build());
    }

    private void setupSliderRunnable() {
        sliderRunnable = () -> {
            if (sliderAdapter.getItemCount() == 0) return;
            currentPage = (currentPage + 1) % sliderAdapter.getItemCount();
            imageSlider.setCurrentItem(currentPage, true);
        };
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            loggedInUserEmail = null;
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void startSliderTimer() {
        if (sliderRunnable == null) {
            setupSliderRunnable();
        }
        stopSliderTimer();
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                sliderHandler.post(sliderRunnable);
            }
        }, DELAY_MS, PERIOD_MS);
    }

    private void stopSliderTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopSliderTimer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sliderAdapter != null && sliderAdapter.getItemCount() > 0) {
            currentPage = imageSlider.getCurrentItem();
        } else {
            currentPage = 0;
        }
        startSliderTimer();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopSliderTimer();
    }
}