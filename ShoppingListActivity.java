package com.example.pantry;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Function 8: Manage Shopping List */
public class ShoppingListActivity extends AppCompatActivity {

    private Database db;
    private final List<ShoppingEntry> entries = new ArrayList<>();
    private ShoppingAdapter adapter;
    private EditText etName, etQty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_list);
        setTitle("Shopping List");

        ActionBar ab = getSupportActionBar();
        if (ab != null) ab.setDisplayHomeAsUpEnabled(true);

        db = new Database(this);
        etName = findViewById(R.id.etName);
        etQty = findViewById(R.id.etQty);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnClear = findViewById(R.id.btnClear);
        ListView lv = findViewById(R.id.lvShopping);

        adapter = new ShoppingAdapter(this, entries, new ShoppingAdapter.Listener() {
            @Override
            public void onBoughtChanged(ShoppingEntry entry, boolean bought) {
                db.setBought(entry.id, bought);
                loadList();
            }

            @Override
            public void onDelete(ShoppingEntry entry) {
                db.deleteShoppingEntry(entry.id);
                Toast.makeText(ShoppingListActivity.this, "Entry deleted", Toast.LENGTH_SHORT).show();
                loadList();
            }
        });
        lv.setAdapter(adapter);
        lv.setEmptyView(findViewById(R.id.tvEmpty));

        btnAdd.setOnClickListener(v -> addEntry());
        btnClear.setOnClickListener(v -> {
            int n = db.clearBought();
            Toast.makeText(this, n + " bought entr" + (n == 1 ? "y" : "ies") + " cleared",
                    Toast.LENGTH_SHORT).show();
            loadList();
        });

        loadList();
    }

    private void addEntry() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Enter an item name");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(etQty.getText().toString().trim());
        } catch (NumberFormatException e) {
            etQty.setError("Invalid");
            return;
        }
        if (qty < 1) {
            etQty.setError("Min 1");
            return;
        }
        db.addShoppingEntry(null, name, qty);
        etName.setText("");
        etQty.setText("1");
        Toast.makeText(this, "Added to shopping list", Toast.LENGTH_SHORT).show();
        loadList();
    }

    private void loadList() {
        entries.clear();
        entries.addAll(db.getShoppingList());
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}