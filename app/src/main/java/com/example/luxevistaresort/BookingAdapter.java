package com.example.luxevistaresort;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private List<Booking> bookingList;
    private Context context;
    private DatabaseHelper databaseHelper;

    public BookingAdapter(List<Booking> bookingList, Context context) {
        this.bookingList = bookingList;
        this.context = context;
        this.databaseHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull final BookingViewHolder holder, int position) {
        Booking currentBooking = bookingList.get(position);
        holder.textViewBookingType.setText(currentBooking.getBookingType() + " Booking");
        holder.textViewItemName.setText(currentBooking.getItemName());
        String dateTime = currentBooking.getDateTime();
        holder.textViewBookingDateTime.setText(dateTime != null && !dateTime.isEmpty() ? "Date & Time: " + dateTime : "Date & Time: Not Applicable");
        holder.textViewConfirmationId.setText("Confirmation ID: " + currentBooking.getConfirmationId());

        holder.buttonCancelBooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int adapterPosition = holder.getAdapterPosition();
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    Booking bookingToRemove = bookingList.get(adapterPosition);

                    if (databaseHelper.deleteBooking(bookingToRemove.getConfirmationId())) {
                        bookingList.remove(adapterPosition);
                        notifyItemRemoved(adapterPosition);
                        Toast.makeText(context, "Booking Cancelled", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Failed to cancel booking", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewBookingType;
        public TextView textViewItemName;
        public TextView textViewBookingDateTime;
        public TextView textViewConfirmationId;
        public Button buttonCancelBooking;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewBookingType = itemView.findViewById(R.id.textViewBookingType);
            textViewItemName = itemView.findViewById(R.id.textViewItemName);
            textViewBookingDateTime = itemView.findViewById(R.id.textViewBookingDateTime);
            textViewConfirmationId = itemView.findViewById(R.id.textViewConfirmationId);
            buttonCancelBooking = itemView.findViewById(R.id.buttonCancelBooking);
        }
    }
}