package com.example.luxevistaresort;

import java.util.UUID;
import java.util.Calendar;
import java.util.Locale;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RoomDetailsActivity extends AppCompatActivity {

    private ImageView imageViewRoomDetails;
    private TextView textViewRoomTypeDetails;
    private TextView textViewPriceDetails;
    private TextView textViewDescriptionDetails;
    private Button buttonBookNow;
    private DatabaseHelper databaseHelper;
    private TextView textViewSelectedDate;
    private Button buttonPickDate;
    private TextView textViewSelectedTime;
    private Button buttonPickTime;
    private int year, month, day, hour, minute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        imageViewRoomDetails = findViewById(R.id.imageViewRoomDetails);
        textViewRoomTypeDetails = findViewById(R.id.textViewRoomTypeDetails);
        textViewPriceDetails = findViewById(R.id.textViewPriceDetails);
        textViewDescriptionDetails = findViewById(R.id.textViewDescriptionDetails);
        buttonBookNow = findViewById(R.id.buttonBookNow);
        textViewSelectedDate = findViewById(R.id.textViewSelectedDate);
        buttonPickDate = findViewById(R.id.buttonPickDate);
        textViewSelectedTime = findViewById(R.id.textViewSelectedTime);
        buttonPickTime = findViewById(R.id.buttonPickTime);

        databaseHelper = new DatabaseHelper(this);

        int roomIndex = getIntent().getIntExtra("ROOM_INDEX", -1);

        if (roomIndex >= 0 && roomIndex < RoomListActivity.roomList.size()) {
            Room selectedRoom = RoomListActivity.roomList.get(roomIndex);

            imageViewRoomDetails.setImageResource(selectedRoom.getImageResourceId());
            textViewRoomTypeDetails.setText(selectedRoom.getRoomType());
            textViewPriceDetails.setText("Rs" + String.format("%.2f", selectedRoom.getPricePerNight()));
            textViewDescriptionDetails.setText(selectedRoom.getDescription());

            buttonPickDate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final Calendar c = Calendar.getInstance();
                    year = c.get(Calendar.YEAR);
                    month = c.get(Calendar.MONTH);
                    day = c.get(Calendar.DAY_OF_MONTH);

                    android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                            RoomDetailsActivity.this,
                            (view, year, monthOfYear, dayOfMonth) -> {
                                RoomDetailsActivity.this.year = year;
                                RoomDetailsActivity.this.month = monthOfYear;
                                RoomDetailsActivity.this.day = dayOfMonth;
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

                    TimePickerDialog timePickerDialog = new TimePickerDialog(
                            RoomDetailsActivity.this,
                            (view, hourOfDay, minute) -> {
                                RoomDetailsActivity.this.hour = hourOfDay;
                                RoomDetailsActivity.this.minute = minute;
                                textViewSelectedTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
                            }, hour, minute, android.text.format.DateFormat.is24HourFormat(RoomDetailsActivity.this));
                    timePickerDialog.show();
                }
            });

            buttonBookNow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String roomType = selectedRoom.getRoomType();
                    String selectedDate = textViewSelectedDate.getText().toString();
                    String selectedTime = textViewSelectedTime.getText().toString();

                    String bookingDateTime = "";
                    if (!selectedDate.equals("Not selected") && !selectedTime.equals("Not selected")) {
                        bookingDateTime = selectedDate + " " + selectedTime;
                    } else {
                        Toast.makeText(RoomDetailsActivity.this, "Please select a date and time", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String confirmationId = UUID.randomUUID().toString().substring(0, 8);

                    Booking booking = new Booking("Room", roomType, bookingDateTime, confirmationId);

                    if (databaseHelper.addBooking(booking) > 0) {
                        Toast.makeText(RoomDetailsActivity.this,
                                roomType + " booked for " + bookingDateTime + "! Confirmation ID: " + confirmationId,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(RoomDetailsActivity.this,
                                "Failed to book room",
                                Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            finish();
        }
    }
}