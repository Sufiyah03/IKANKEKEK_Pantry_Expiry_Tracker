package com.example.pantry;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class ShoppingAdapter extends ArrayAdapter<ShoppingEntry> {

    public interface Listener {
        void onBoughtChanged(ShoppingEntry entry, boolean bought);
        void onDelete(ShoppingEntry entry);
    }

    private final Listener listener;

    public ShoppingAdapter(Context context, List<ShoppingEntry> list, Listener listener) {
        super(context, 0, list);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_item_shopping, parent, false);
        }
        ShoppingEntry e = getItem(position);

        CheckBox cb = convertView.findViewById(R.id.cbBought);
        TextView tvName = convertView.findViewById(R.id.tvName);
        TextView tvQty = convertView.findViewById(R.id.tvQty);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDelete);

        cb.setOnCheckedChangeListener(null); // avoid triggering while recycling
        cb.setChecked(e.bought);
        cb.setOnCheckedChangeListener((b, checked) -> listener.onBoughtChanged(e, checked));

        tvName.setText(e.name);
        tvQty.setText("x" + e.quantity);
        if (e.bought) {
            tvName.setPaintFlags(tvName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            tvName.setPaintFlags(tvName.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }
        btnDelete.setOnClickListener(v -> listener.onDelete(e));
        return convertView;
    }
}
