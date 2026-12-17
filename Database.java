package com.example.pantry;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class Database extends SQLiteOpenHelper {

    // Change this number to change the "expiring soon" period (used everywhere)
    public static final int EXPIRING_DAYS = 3;

    private static final String DB_NAME = "pantry.db";
    private static final int DB_VERSION = 1;

    private static final String[] DEFAULT_CATEGORIES = {
            "Dairy", "Meat", "Seafood", "Vegetable", "Fruit",
            "Bakery", "Frozen", "Snack", "Drinks", "Others"
    };

    // days_left is calculated by SQLite (julianday), not in Java
    private static final String ITEM_SELECT =
            "SELECT i.item_id, i.category_id, c.name, i.name, i.quantity, i.unit, " +
                    "i.storage, i.expiry_date, i.status, " +
                    "CAST(ROUND(julianday(i.expiry_date) - julianday(date('now','localtime'))) AS INTEGER) " +
                    "FROM items i JOIN categories c ON c.category_id = i.category_id ";

    public Database(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories (" +
                "category_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE items (" +
                "item_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity >= 0), " +
                "unit TEXT, " +
                "storage TEXT NOT NULL DEFAULT 'Pantry' CHECK (storage IN ('Fridge','Freezer','Pantry')), " +
                "expiry_date TEXT NOT NULL, " +
                "status TEXT NOT NULL DEFAULT 'IN_STOCK' CHECK (status IN ('IN_STOCK','USED','DISCARDED')), " +
                "added_at TEXT NOT NULL DEFAULT (datetime('now','localtime')), " +
                "FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE RESTRICT)");

        db.execSQL("CREATE TABLE shopping_list (" +
                "list_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "item_id INTEGER, " +
                "item_name TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL DEFAULT 1, " +
                "is_bought INTEGER NOT NULL DEFAULT 0 CHECK (is_bought IN (0,1)), " +
                "FOREIGN KEY (item_id) REFERENCES items(item_id) ON DELETE SET NULL)");

        for (String name : DEFAULT_CATEGORIES) {
            ContentValues cv = new ContentValues();
            cv.put("name", name);
            db.insert("categories", null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS shopping_list");
        db.execSQL("DROP TABLE IF EXISTS items");
        db.execSQL("DROP TABLE IF EXISTS categories");
        onCreate(db);
    }

    // ===================== ITEMS =====================

    private Item readItem(Cursor c) {
        Item item = new Item();
        item.id = c.getLong(0);
        item.categoryId = c.getLong(1);
        item.categoryName = c.getString(2);
        item.name = c.getString(3);
        item.quantity = c.getInt(4);
        item.unit = c.getString(5);
        item.storage = c.getString(6);
        item.expiryDate = c.getString(7);
        item.status = c.getString(8);
        item.daysLeft = c.getInt(9);
        return item;
    }

    private List<Item> queryItems(String sql, String[] args) {
        List<Item> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(readItem(c));
            }
        }
        return list;
    }

    /** Function 1: all IN_STOCK items, nearest expiry first. Optional search by name. */
    public List<Item> getPantryItems(String search) {
        String sql = ITEM_SELECT + "WHERE i.status = 'IN_STOCK' ";
        String[] args = null;
        if (search != null && !search.trim().isEmpty()) {
            sql += "AND i.name LIKE ? ";
            args = new String[]{"%" + search.trim() + "%"};
        }
        sql += "ORDER BY i.expiry_date ASC, i.name ASC";
        return queryItems(sql, args);
    }

    /** Function 6: expired or expiring within EXPIRING_DAYS days. */
    public List<Item> getExpiringItems() {
        String sql = ITEM_SELECT +
                "WHERE i.status = 'IN_STOCK' " +
                "AND i.expiry_date <= date('now','localtime','+' || ? || ' days') " +
                "ORDER BY i.expiry_date ASC, i.name ASC";
        return queryItems(sql, new String[]{String.valueOf(EXPIRING_DAYS)});
    }

    public Item getItemById(long id) {
        List<Item> list = queryItems(ITEM_SELECT + "WHERE i.item_id = ?",
                new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    private ContentValues itemValues(Item item) {
        ContentValues cv = new ContentValues();
        cv.put("category_id", item.categoryId);
        cv.put("name", item.name);
        cv.put("quantity", item.quantity);
        cv.put("unit", item.unit);
        cv.put("storage", item.storage);
        cv.put("expiry_date", item.expiryDate);
        return cv;
    }

    /** Function 2: add item. */
    public long insertItem(Item item) {
        return getWritableDatabase().insert("items", null, itemValues(item));
    }

    /** Function 3: update item. */
    public int updateItem(Item item) {
        return getWritableDatabase().update("items", itemValues(item),
                "item_id = ?", new String[]{String.valueOf(item.id)});
    }

    /** Function 4: delete item. */
    public int deleteItem(long id) {
        return getWritableDatabase().delete("items",
                "item_id = ?", new String[]{String.valueOf(id)});
    }

    /** Function 5: status = "USED" or "DISCARDED". */
    public int updateStatus(long id, String status) {
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        return getWritableDatabase().update("items", cv,
                "item_id = ?", new String[]{String.valueOf(id)});
    }

    // ===================== CATEGORIES =====================

    public List<Category> getCategories() {
        List<Category> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT category_id, name FROM categories ORDER BY name ASC", null)) {
            while (c.moveToNext()) {
                list.add(new Category(c.getLong(0), c.getString(1)));
            }
        }
        return list;
    }

    /** returns false if the name already exists */
    public boolean addCategory(String name) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        return getWritableDatabase().insert("categories", null, cv) != -1;
    }

    /** returns false if the new name already exists */
    public boolean renameCategory(long id, String newName) {
        ContentValues cv = new ContentValues();
        cv.put("name", newName);
        try {
            return getWritableDatabase().update("categories", cv,
                    "category_id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    /** returns false if the category is still used by an item (ON DELETE RESTRICT) */
    public boolean deleteCategory(long id) {
        try {
            return getWritableDatabase().delete("categories",
                    "category_id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    // ===================== SHOPPING LIST =====================

    public List<ShoppingEntry> getShoppingList() {
        List<ShoppingEntry> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT list_id, item_id, item_name, quantity, is_bought FROM shopping_list " +
                        "ORDER BY is_bought ASC, list_id DESC", null)) {
            while (c.moveToNext()) {
                ShoppingEntry e = new ShoppingEntry();
                e.id = c.getLong(0);
                e.itemId = c.isNull(1) ? null : c.getLong(1);
                e.name = c.getString(2);
                e.quantity = c.getInt(3);
                e.bought = c.getInt(4) == 1;
                list.add(e);
            }
        }
        return list;
    }

    /** itemId = null when added by hand */
    public long addShoppingEntry(Long itemId, String name, int quantity) {
        ContentValues cv = new ContentValues();
        if (itemId == null) {
            cv.putNull("item_id");
        } else {
            cv.put("item_id", itemId);
        }
        cv.put("item_name", name);
        cv.put("quantity", quantity);
        cv.put("is_bought", 0);
        return getWritableDatabase().insert("shopping_list", null, cv);
    }

    public int setBought(long listId, boolean bought) {
        ContentValues cv = new ContentValues();
        cv.put("is_bought", bought ? 1 : 0);
        return getWritableDatabase().update("shopping_list", cv,
                "list_id = ?", new String[]{String.valueOf(listId)});
    }

    public int deleteShoppingEntry(long listId) {
        return getWritableDatabase().delete("shopping_list",
                "list_id = ?", new String[]{String.valueOf(listId)});
    }

    public int clearBought() {
        return getWritableDatabase().delete("shopping_list",
                "is_bought = ?", new String[]{"1"});
    }
}
