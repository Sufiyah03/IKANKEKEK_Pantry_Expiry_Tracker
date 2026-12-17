package com.example.pantry;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class ItemAdapter extends ArrayAdapter<Item> {

    private static final int RED = 0xFFD32F2F;
    private static final int ORANGE = 0xFFF57C00;
    private static final int GREEN = 0xFF388E3C;

    public ItemAdapter(Context context, List<Item> items) {
        super(context, 0, items);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_item_pantry, parent, false);
        }
        Item item = getItem(position);

        View indicator = convertView.findViewById(R.id.viewIndicator);
        TextView tvName = convertView.findViewById(R.id.tvName);
        TextView tvDetails = convertView.findViewById(R.id.tvDetails);
        TextView tvExpiry = convertView.findViewById(R.id.tvExpiry);

        int color;
        String expiryText;
        if (item.daysLeft < 0) {
            color = RED;
            expiryText = "Expired " + Math.abs(item.daysLeft) + " day(s) ago";
        } else if (item.daysLeft == 0) {
            color = ORANGE;
            expiryText = "Expires today";
        } else if (item.daysLeft <= Database.EXPIRING_DAYS) {
            color = ORANGE;
            expiryText = item.daysLeft + " day(s) left";
        } else {
            color = GREEN;
            expiryText = item.daysLeft + " day(s) left";
        }

        String unit = (item.unit == null) ? "" : " " + item.unit;
        indicator.setBackgroundColor(color);
        tvName.setText(item.name);
        tvDetails.setText(item.categoryName + " • " + item.quantity + unit
                + " • " + item.storage + "\nExp: " + item.expiryDate);
        tvExpiry.setText(expiryText);
        tvExpiry.setTextColor(color);
        return convertView;
    }
}
