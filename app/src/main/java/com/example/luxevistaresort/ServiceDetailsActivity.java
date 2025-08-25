package com.example.luxevistaresort;

import java.util.UUID;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class ServiceDetailsActivity extends AppCompatActivity {

    private ImageView imageViewServiceDetails;
    private TextView textViewServiceNameDetails;
    private TextView textViewServicePriceDetails;
    private TextView textViewServiceAvailabilityDetails;
    private TextView textViewServiceDurationDetails;
    private TextView textViewServiceDescriptionDetails;
    private Button buttonBookService;
    private DatabaseHelper databaseHelper;
    private TextView textViewSelectedDate;
    private Button buttonPickDate;
    private TextView textViewSelectedTime;
    private Button buttonPickTime;
    private int year, month, day, hour, minute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_details);

        imageViewServiceDetails = findViewById(R.id.imageViewServiceDetails);
        textViewServiceNameDetails = findViewById(R.id.textViewServiceNameDetails);
        textViewServicePriceDetails = findViewById(R.id.textViewServicePriceDetails);
        textViewServiceAvailabilityDetails = findViewById(R.id.textViewServiceAvailabilityDetails);
        textViewServiceDurationDetails = findViewById(R.id.textViewServiceDurationDetails);
        textViewServiceDescriptionDetails = findViewById(R.id.textViewServiceDescriptionDetails);
        buttonBookService = findViewById(R.id.buttonBookService);
        textViewSelectedDate = findViewById(R.id.textViewSelectedDate);
        buttonPickDate = findViewById(R.id.buttonPickDate);
        textViewSelectedTime = findViewById(R.id.textViewSelectedTime);
        buttonPickTime = findViewById(R.id.buttonPickTime);

        databaseHelper = new DatabaseHelper(this);

        int serviceIndex = getIntent().getIntExtra("SERVICE_INDEX", -1);

        if (serviceIndex >= 0 && serviceIndex < ServiceListActivity.serviceList.size()) {
            Service selectedService = ServiceListActivity.serviceList.get(serviceIndex);

            imageViewServiceDetails.setImageResource(selectedService.getImageResourceId());
            textViewServiceNameDetails.setText(selectedService.getName());
            textViewServicePriceDetails.setText("Rs" + String.format("%.2f", selectedService.getPrice()));
            textViewServiceAvailabilityDetails.setText("Availability: " + selectedService.getAvailability());
            textViewServiceDurationDetails.setText("Duration: " + selectedService.getDuration());
            textViewServiceDescriptionDetails.setText(selectedService.getDescription());

            buttonPickDate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final Calendar c = Calendar.getInstance();
                    year = c.get(Calendar.YEAR);
                    month = c.get(Calendar.MONTH);
                    day = c.get(Calendar.DAY_OF_MONTH);

                    android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(ServiceDetailsActivity.this,
                            (view, year, monthOfYear, dayOfMonth) -> {
                                ServiceDetailsActivity.this.year = year;
                                ServiceDetailsActivity.this.month = monthOfYear;
                                ServiceDetailsActivity.this.day = dayOfMonth;
                                textViewSelectedDate.setText(String.format(Locale.getDefault(), "%d-%02d-%02d", year, monthOfYear + 1, dayOfMonth));
                            }, year, month, day);
                    datePickerDialog.show();
                }
            });

            buttonPickTime.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final Calendar c = Calendar.getInstance();
                    hour = c.get(Calendar.HOUR_OF_DAY);
                    minute = c.get(Calendar.MINUTE);

                    TimePickerDialog timePickerDialog = new TimePickerDialog(ServiceDetailsActivity.this,
                            (view, hourOfDay, minute) -> {
                                ServiceDetailsActivity.this.hour = hourOfDay;
                                ServiceDetailsActivity.this.minute = minute;
                                textViewSelectedTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
                            }, hour, minute, android.text.format.DateFormat.is24HourFormat(ServiceDetailsActivity.this));
                    timePickerDialog.show();
                }
            });

            buttonBookService.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String serviceName = selectedService.getName();
                    String selectedDate = textViewSelectedDate.getText().toString();
                    String selectedTime = textViewSelectedTime.getText().toString();

                    String bookingDateTime = "";
                    if (!selectedDate.equals("Not selected") && !selectedTime.equals("Not selected")) {
                        bookingDateTime = selectedDate + " " + selectedTime;
                    } else {
                        Toast.makeText(ServiceDetailsActivity.this, "Please select a date and time", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String confirmationId = UUID.randomUUID().toString().substring(0, 8);

                    Booking booking = new Booking("Service", serviceName, bookingDateTime, confirmationId);

                    if (databaseHelper.addBooking(booking) > 0) {
                        Toast.makeText(ServiceDetailsActivity.this,
                                serviceName + " booked for " + bookingDateTime + "! Confirmation ID: " + confirmationId,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ServiceDetailsActivity.this,
                                "Failed to book service",
                                Toast.LENGTH_SHORT).show();
                    }
                }
            });

        } else {
            finish();
        }
    }
}