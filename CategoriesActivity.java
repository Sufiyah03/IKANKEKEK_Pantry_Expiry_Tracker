package com.example.pantry;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Function 7: Manage Categories */
public class CategoriesActivity extends AppCompatActivity {

    private Database db;
    private final List<Category> categories = new ArrayList<>();
    private ArrayAdapter<Category> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);
        setTitle("Categories");

        ActionBar ab = getSupportActionBar();
        if (ab != null) ab.setDisplayHomeAsUpEnabled(true);

        db = new Database(this);
        ListView lv = findViewById(R.id.lvCategories);
        FloatingActionButton fab = findViewById(R.id.fab);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        lv.setAdapter(adapter);
        lv.setEmptyView(findViewById(R.id.tvEmpty));

        fab.setOnClickListener(v -> showNameDialog("Add category", "", name -> {
            if (db.addCategory(name)) {
                Toast.makeText(this, "Category added", Toast.LENGTH_SHORT).show();
                loadCategories();
            } else {
                Toast.makeText(this, "Category already exists", Toast.LENGTH_SHORT).show();
            }
        }));

        lv.setOnItemClickListener((parent, view, position, id) -> {
            Category cat = categories.get(position);
            String[] options = {"Rename", "Delete"};
            new AlertDialog.Builder(this)
                    .setTitle(cat.name)
                    .setItems(options, (d, which) -> {
                        if (which == 0) renameCategory(cat);
                        else confirmDelete(cat);
                    })
                    .show();
        });

        loadCategories();
    }

    private void loadCategories() {
        categories.clear();
        categories.addAll(db.getCategories());
        adapter.notifyDataSetChanged();
    }

    private void renameCategory(Category cat) {
        showNameDialog("Rename category", cat.name, name -> {
            if (db.renameCategory(cat.id, name)) {
                Toast.makeText(this, "Category renamed", Toast.LENGTH_SHORT).show();
                loadCategories();
            } else {
                Toast.makeText(this, "Category name already exists", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(Category cat) {
        new AlertDialog.Builder(this)
                .setTitle("Delete category")
                .setMessage("Delete \"" + cat.name + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    if (db.deleteCategory(cat.id)) {
                        Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("Cannot delete")
                                .setMessage("\"" + cat.name + "\" is still used by one or more items.")
                                .setPositiveButton("OK", null)
                                .show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showNameDialog(String title, String initial, Consumer<String> onOk) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Category name");
        input.setText(initial);
        input.setSelection(input.getText().length());

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        FrameLayout box = new FrameLayout(this);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Category name cannot be empty", Toast.LENGTH_SHORT).show();
                    } else {
                        onOk.accept(name);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
