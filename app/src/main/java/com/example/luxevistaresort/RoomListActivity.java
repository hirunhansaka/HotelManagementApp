package com.example.luxevistaresort;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class RoomListActivity extends AppCompatActivity {

    private RecyclerView recyclerViewRooms;
    private RoomAdapter roomAdapter;
    public static List<Room> roomList;
    private Spinner spinnerRoomTypeFilter;
    private EditText editTextMaxPrice;
    private Button buttonApplyFilters;
    private List<Room> originalRoomList;
    private Spinner spinnerSortBy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        // Initialize views
        recyclerViewRooms = findViewById(R.id.recyclerViewRooms);
        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));
        spinnerRoomTypeFilter = findViewById(R.id.spinnerRoomTypeFilter);
        editTextMaxPrice = findViewById(R.id.editTextMaxPrice);
        buttonApplyFilters = findViewById(R.id.buttonApplyFilters);
        spinnerSortBy = findViewById(R.id.spinnerSortBy);


        roomList = new ArrayList<>();
// Luxury Suites
        roomList.add(new Room("Ocean View Suite", "Luxurious suite with private balcony, king-size bed, and panoramic ocean views. Includes premium amenities and 24/7 concierge service.", 20000.00, true, R.drawable.ocean_suite));
        roomList.add(new Room("Presidential Suite", "Ultimate luxury with separate living/dining areas, Jacuzzi, and private beach access. Butler service included.", 25000.00, true, R.drawable.presidential_suite));

// Deluxe Rooms
        roomList.add(new Room("Deluxe Ocean View", "Spacious room with partial ocean view, marble bathroom, and premium bedding. Ideal for couples.", 10000.00, true, R.drawable.deluxe_ocean));
        roomList.add(new Room("Deluxe Garden View", "Elegant room overlooking tropical gardens, with a cozy seating area and modern amenities.", 12000.00, true, R.drawable.deluxe_garden));

// Family Options
        roomList.add(new Room("Family Suite", "Two-bedroom suite with kitchenette, kid-friendly amenities, and direct pool access. Sleeps up to 5.", 15000.00, true, R.drawable.family_suite));
        roomList.add(new Room("Connecting Rooms", "Two standard rooms with an interconnecting door. Perfect for families or groups.", 30000.00, true, R.drawable.connecting_rooms));

// Standard Rooms
        roomList.add(new Room("Standard Double", "Comfortable room with two double beds, work desk, and basic amenities. No view.", 7500.00, true, R.drawable.standard_double));
        roomList.add(new Room("Standard Single", "Compact room with a queen bed, ideal for solo travelers. Limited availability.", 7000.00, false, R.drawable.standard_single));

// Specialty Rooms
        roomList.add(new Room("Honeymoon Bungalow", "Private beachfront bungalow with a plunge pool, champagne on arrival, and sunset views.", 26000.00, true, R.drawable.honeymoon_bungalow));
        roomList.add(new Room("Executive Loft", "Modern loft-style room with a workspace, Nespresso machine, and city/skyline views.", 17000.00, true, R.drawable.executive_loft));
        originalRoomList = new ArrayList<>(roomList);


        List<String> roomTypes = roomList.stream().map(Room::getRoomType).distinct().collect(Collectors.toList());
        roomTypes.add(0, "All");
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roomTypes);
        spinnerRoomTypeFilter.setAdapter(typeAdapter);


        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Default", "Price: Low to High", "Price: High to Low", "Availability", "Room Type"});
        spinnerSortBy.setAdapter(sortAdapter);


        roomAdapter = new RoomAdapter(this, roomList);
        recyclerViewRooms.setAdapter(roomAdapter);


        buttonApplyFilters.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFilters();
            }
        });


        spinnerSortBy.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortRooms(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void applyFilters() {
        String selectedRoomType = spinnerRoomTypeFilter.getSelectedItem().toString();
        String maxPriceStr = editTextMaxPrice.getText().toString().trim();
        double maxPrice = Double.MAX_VALUE;

        if (!TextUtils.isEmpty(maxPriceStr)) {
            try {
                maxPrice = Double.parseDouble(maxPriceStr);
            } catch (NumberFormatException e) {
                editTextMaxPrice.setError("Invalid price");
                return;
            }
        }

        double finalMaxPrice = maxPrice;
        List<Room> filteredList = originalRoomList.stream()
                .filter(room -> (selectedRoomType.equals("All") || room.getRoomType().equals(selectedRoomType)))
                .filter(room -> room.getPricePerNight() <= finalMaxPrice)
                .collect(Collectors.toList());

        roomList.clear();
        roomList.addAll(filteredList);
        sortRooms(spinnerSortBy.getSelectedItem().toString()); // Apply current sort after filtering
    }

    private void sortRooms(String sortBy) {
        switch (sortBy) {
            case "Price: Low to High":
                roomList.sort(Comparator.comparingDouble(Room::getPricePerNight));
                break;
            case "Price: High to Low":
                roomList.sort(Comparator.comparingDouble(Room::getPricePerNight).reversed());
                break;
            case "Availability":
                roomList.sort(Comparator.comparing(Room::isAvailable).reversed()); // Available rooms first
                break;
            case "Room Type":
                roomList.sort(Comparator.comparing(Room::getRoomType));
                break;
            default: // "Default"
                roomList.clear();
                roomList.addAll(originalRoomList.stream()
                        .filter(room -> (spinnerRoomTypeFilter.getSelectedItem().toString().equals("All") || room.getRoomType().equals(spinnerRoomTypeFilter.getSelectedItem().toString())))
                        .filter(room -> room.getPricePerNight() <= (TextUtils.isEmpty(editTextMaxPrice.getText().toString()) ? Double.MAX_VALUE : Double.parseDouble(editTextMaxPrice.getText().toString())))
                        .collect(Collectors.toList()));
                break;
        }
        roomAdapter.notifyDataSetChanged();
    }
}