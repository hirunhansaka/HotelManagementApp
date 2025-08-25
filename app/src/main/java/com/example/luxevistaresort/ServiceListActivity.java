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

public class ServiceListActivity extends AppCompatActivity {

    private RecyclerView recyclerViewServices;
    private ServiceAdapter serviceAdapter;
    public static List<Service> serviceList;
    private List<Service> originalServiceList;
    private Spinner spinnerCategoryFilter;
    private EditText editTextMaxPrice;
    private Button buttonApplyFilters;
    private Spinner spinnerSortBy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_list);


        recyclerViewServices = findViewById(R.id.recyclerViewServices);
        recyclerViewServices.setLayoutManager(new LinearLayoutManager(this));
        spinnerCategoryFilter = findViewById(R.id.spinnerCategoryFilter);
        editTextMaxPrice = findViewById(R.id.editTextMaxPrice);
        buttonApplyFilters = findViewById(R.id.buttonApplyFilters);
        spinnerSortBy = findViewById(R.id.spinnerSortBy);


        serviceList = new ArrayList<>();
// Spa Services
        serviceList.add(new Service("Aromatherapy Massage", "Relaxing full-body massage with essential oils.", 7500.00, "Spa", "Daily 10 AM - 7 PM", "60 minutes", R.drawable.spa_aro));
        serviceList.add(new Service("Hot Stone Massage", "Deeply relaxing massage using heated stones.", 9000.00, "Spa", "Daily 11 AM - 8 PM", "75 minutes", R.drawable.spa_hot));
        serviceList.add(new Service("Couples Massage", "Side-by-side massage for two in a private suite.", 5000.00, "Spa", "Daily 12 PM - 9 PM", "90 minutes", R.drawable.spa_couple));

// Dining Services
        serviceList.add(new Service("Fine Dining Experience", "Exquisite multi-course meal at our signature restaurant.", 3000.00, "Dining", "Daily 7 PM - 10 PM", "2 hours", R.drawable.fine_dining));
        serviceList.add(new Service("Seafood Grill Night", "Freshly grilled seafood by the ocean.", 9500.00, "Dining", "Friday & Saturday 6 PM - 10 PM", "2 hours", R.drawable.fine_seafood));
        serviceList.add(new Service("Breakfast Buffet", "Gourmet breakfast with ocean views.", 3500.00, "Dining", "Daily 7 AM - 11 AM", "1 hour", R.drawable.fine_breakfast));

// Activities
        serviceList.add(new Service("Guided Beach Tour", "Explore the beautiful coastline with our expert guide.", 4000.00, "Activity", "Daily 9 AM & 2 PM", "3 hours", R.drawable.beach_tour));
        serviceList.add(new Service("Sunset Boat Cruise", "Enjoy a scenic cruise during sunset.", 5500.00, "Activity", "Daily 5 PM - 7 PM", "2 hours", R.drawable.beach_sunset));
        serviceList.add(new Service("Snorkeling Adventure", "Discover vibrant coral reefs with equipment provided.", 6500.00, "Activity", "Daily 10 AM - 3 PM", "2.5 hours", R.drawable.beach_snork));

// Cabana Rentals
        serviceList.add(new Service("Poolside Cabana Rental", "Enjoy a private cabana by the pool.", 6000.00, "Cabana", "Daily 9 AM - 6 PM", "Full day", R.drawable.poolside_cabana));
        serviceList.add(new Service("Beachfront Cabana Rental", "Exclusive cabana steps from the ocean.", 8000.00, "Cabana", "Daily 8 AM - 7 PM", "Full day", R.drawable.poolside_beach));

// Additional Premium Services
        serviceList.add(new Service("Private Yoga Session", "Personalized yoga class at sunrise or sunset.", 5000.00, "Wellness", "Daily 6 AM & 5 PM", "60 minutes", R.drawable.yoga));
        serviceList.add(new Service("Champagne Sunset Package", "Private cabana with champagne and gourmet snacks.", 6000.00, "Premium", "Daily 4 PM - 7 PM", "2 hours", R.drawable.sun_cam));
        originalServiceList = new ArrayList<>(serviceList);


        List<String> categories = serviceList.stream().map(Service::getCategory).distinct().collect(Collectors.toList());
        categories.add(0, "All");
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategoryFilter.setAdapter(categoryAdapter);


        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Default", "Price: Low to High", "Price: High to Low", "Category"});
        spinnerSortBy.setAdapter(sortAdapter);


        serviceAdapter = new ServiceAdapter(this, serviceList);
        recyclerViewServices.setAdapter(serviceAdapter);


        buttonApplyFilters.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFilters();
            }
        });


        spinnerSortBy.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortServices(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void applyFilters() {
        String selectedCategory = spinnerCategoryFilter.getSelectedItem().toString();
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
        List<Service> filteredList = originalServiceList.stream()
                .filter(service -> (selectedCategory.equals("All") || service.getCategory().equals(selectedCategory)))
                .filter(service -> service.getPrice() <= finalMaxPrice)
                .collect(Collectors.toList());

        serviceList.clear();
        serviceList.addAll(filteredList);
        sortServices(spinnerSortBy.getSelectedItem().toString());
    }

    private void sortServices(String sortBy) {
        switch (sortBy) {
            case "Price: Low to High":
                serviceList.sort(Comparator.comparingDouble(Service::getPrice));
                break;
            case "Price: High to Low":
                serviceList.sort(Comparator.comparingDouble(Service::getPrice).reversed());
                break;
            case "Category":
                serviceList.sort(Comparator.comparing(Service::getCategory));
                break;
            default:
                serviceList.clear();
                serviceList.addAll(originalServiceList.stream()
                        .filter(service -> (spinnerCategoryFilter.getSelectedItem().toString().equals("All") || service.getCategory().equals(spinnerCategoryFilter.getSelectedItem().toString())))
                        .filter(service -> service.getPrice() <= (TextUtils.isEmpty(editTextMaxPrice.getText().toString()) ? Double.MAX_VALUE : Double.parseDouble(editTextMaxPrice.getText().toString())))
                        .collect(Collectors.toList()));
                break;
        }
        serviceAdapter.notifyDataSetChanged();
    }
}