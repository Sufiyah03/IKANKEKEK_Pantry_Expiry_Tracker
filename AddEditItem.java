package com.example.pantry;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Function 2: Add Item and Function 3: Update Item (same screen). */
public class AddEditItem extends AppCompatActivity {

    private final String[] storages = {"Fridge", "Freezer", "Pantry"};

    private Database db;
    private EditText etName, etQuantity, etUnit, etExpiry;
    private Spinner spCategory, spStorage;
    private List<Category> categories;
    private long itemId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_item);

        ActionBar ab = getSupportActionBar();
        if (ab != null) ab.setDisplayHomeAsUpEnabled(true);

        db = new Database(this);
        etName = findViewById(R.id.etName);
        etQuantity = findViewById(R.id.etQuantity);
        etUnit = findViewById(R.id.etUnit);
        etExpiry = findViewById(R.id.etExpiry);
        spCategory = findViewById(R.id.spCategory);
        spStorage = findViewById(R.id.spStorage);
        Button btnSave = findViewById(R.id.btnSave);

        // Category Spinner loaded from the categories table
        categories = db.getCategories();
        ArrayAdapter<Category> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        ArrayAdapter<String> storAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, storages);
        storAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStorage.setAdapter(storAdapter);

        itemId = getIntent().getLongExtra("item_id", -1);
        if (itemId != -1) {
            setTitle("Update Item");
            loadItem();
        } else {
            setTitle("Add Item");
            etQuantity.setText("1");
        }

        etExpiry.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> save());
    }

    private void loadItem() {
        Item item = db.getItemById(itemId);
        if (item == null) {
            finish();
            return;
        }
        etName.setText(item.name);
        etQuantity.setText(String.valueOf(item.quantity));
        etUnit.setText(item.unit);
        etExpiry.setText(item.expiryDate);
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).id == item.categoryId) {
                spCategory.setSelection(i);
                break;
            }
        }
        for (int i = 0; i < storages.length; i++) {
            if (storages[i].equals(item.storage)) {
                spStorage.setSelection(i);
                break;
            }
        }
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        String[] p = etExpiry.getText().toString().split("-");
        if (p.length == 3) {
            try {
                cal.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
            } catch (NumberFormatException ignored) { }
        }
        new DatePickerDialog(this, (view, year, month, day) ->
                etExpiry.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String qtyText = etQuantity.getText().toString().trim();
        String unit = etUnit.getText().toString().trim();
        String expiry = etExpiry.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (categories.isEmpty()) {
            Toast.makeText(this, "Please add a category first", Toast.LENGTH_SHORT).show();
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyText);
        } catch (NumberFormatException e) {
            etQuantity.setError("Enter a valid quantity");
            return;
        }
        if (qty < 1) {
            etQuantity.setError("Quantity must be at least 1");
            return;
        }
        if (expiry.isEmpty()) {
            etExpiry.setError("Choose an expiry date");
            Toast.makeText(this, "Please choose an expiry date", Toast.LENGTH_SHORT).show();
            return;
        }

        Item item = new Item();
        item.id = itemId;
        item.categoryId = ((Category) spCategory.getSelectedItem()).id;
        item.name = name;
        item.quantity = qty;
        item.unit = unit.isEmpty() ? null : unit;
        item.storage = (String) spStorage.getSelectedItem();
        item.expiryDate = expiry;

        if (itemId == -1) {
            db.insertItem(item);
            Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show();
        } else {
            db.updateItem(item);
            Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}