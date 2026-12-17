package com.example.pantry;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/** Function 1: View Pantry */
public class MainActivity extends AppCompatActivity {

    private Database db;
    private EditText etSearch;
    private final List<Item> items = new ArrayList<>();
    private ItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("My Pantry");

        db = new Database(this);
        etSearch = findViewById(R.id.etSearch);
        ListView lvItems = findViewById(R.id.lvItems);
        FloatingActionButton fab = findViewById(R.id.fab);

        adapter = new ItemAdapter(this, items);
        lvItems.setAdapter(adapter);
        lvItems.setEmptyView(findViewById(R.id.tvEmpty));

        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditItem.class)));

        lvItems.setOnItemClickListener((parent, view, position, id) ->
                ItemActions.show(this, db, items.get(position), this::loadItems));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { loadItems(); }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems(); // refresh after returning from other screens
    }

    private void loadItems() {
        items.clear();
        items.addAll(db.getPantryItems(etSearch.getText().toString()));
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_expiring) {
            startActivity(new Intent(this, ExpiringSoon.class));
            return true;
        } else if (id == R.id.action_categories) {
            startActivity(new Intent(this, CategoriesActivity.class));
            return true;
        } else if (id == R.id.action_shopping) {
            startActivity(new Intent(this, ShoppingListActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}