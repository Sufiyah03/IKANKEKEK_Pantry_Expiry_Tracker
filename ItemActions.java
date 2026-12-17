package com.example.pantry;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

/** Shared by Pantry and Expiring Soon screens: Edit / Used / Discarded / Delete. */
public class ItemActions {

    public static void show(Context ctx, Database db, Item item, Runnable onChanged) {
        String[] options = {"Edit", "Mark as Used", "Mark as Discarded", "Delete"};
        new AlertDialog.Builder(ctx)
                .setTitle(item.name)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent i = new Intent(ctx, AddEditItem.class);
                        i.putExtra("item_id", item.id);
                        ctx.startActivity(i);
                    } else if (which == 1) {
                        markUsed(ctx, db, item, onChanged);
                    } else if (which == 2) {
                        db.updateStatus(item.id, "DISCARDED");
                        Toast.makeText(ctx, item.name + " marked as discarded", Toast.LENGTH_SHORT).show();
                        onChanged.run();
                    } else {
                        confirmDelete(ctx, db, item, onChanged);
                    }
                })
                .show();
    }

    private static void markUsed(Context ctx, Database db, Item item, Runnable onChanged) {
        db.updateStatus(item.id, "USED");
        new AlertDialog.Builder(ctx)
                .setTitle("Marked as used")
                .setMessage("Add \"" + item.name + "\" to the shopping list?")
                .setPositiveButton("Yes", (d, w) -> {
                    db.addShoppingEntry(item.id, item.name, item.quantity);
                    Toast.makeText(ctx, "Added to shopping list", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .setOnDismissListener(d -> onChanged.run())
                .show();
    }

    private static void confirmDelete(Context ctx, Database db, Item item, Runnable onChanged) {
        new AlertDialog.Builder(ctx)
                .setTitle("Delete item")
                .setMessage("Delete \"" + item.name + "\"? This cannot be undone.")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteItem(item.id);
                    Toast.makeText(ctx, "Item deleted", Toast.LENGTH_SHORT).show();
                    onChanged.run();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}