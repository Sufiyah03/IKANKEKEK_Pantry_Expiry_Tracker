package com.example.pantry;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Function 6: View Expiring Soon */
public class ExpiringSoon extends AppCompatActivity {

    private Database db;
    private final List<Item> items = new ArrayList<>();
    private ItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expiring_soon);
        setTitle("Expiring Soon");

        ActionBar ab = getSupportActionBar();
        if (ab != null) ab.setDisplayHomeAsUpEnabled(true);

        db = new Database(this);
        TextView tvInfo = findViewById(R.id.tvInfo);
        tvInfo.setText("Expired or expiring within " + Database.EXPIRING_DAYS + " days");

        ListView lv = findViewById(R.id.lvItems);
        adapter = new ItemAdapter(this, items);
        lv.setAdapter(adapter);
        lv.setEmptyView(findViewById(R.id.tvEmpty));
        lv.setOnItemClickListener((parent, view, position, id) ->
                ItemActions.show(this, db, items.get(position), this::loadItems));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        items.clear();
        items.addAll(db.getExpiringItems());
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
