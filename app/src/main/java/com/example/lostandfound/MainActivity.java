package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Button;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Main screen of the Lost and Found app.
 * Displays all saved items in a RecyclerView and lets the user filter by category.
 * Also provides a button to add a new Lost/Found listing.
 */
public class MainActivity extends AppCompatActivity {

    // Database helper used to read all stored items from SQLite
    private DatabaseHelper dbHelper;

    // RecyclerView adapter used to display items in the list
    private ItemAdapter adapter;

    // RecyclerView that shows all Lost/Found entries
    private RecyclerView recyclerView;

    // Spinner used to filter items by category
    private Spinner filterSpinner;

    // Keeps track of the currently selected category filter
    private String currentFilter = "All";

    // Used to avoid loading items too early when the spinner is first initialized
    private boolean spinnerInitialized = false;

    /**
     * Launcher used to open AddItemActivity and then refresh the list when returning.
     */
    private final ActivityResultLauncher<Intent> addItemLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> loadItems(currentFilter)
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create the SQLite helper instance
        dbHelper = new DatabaseHelper(this);

        // Connect Java variables to XML views
        recyclerView = findViewById(R.id.recyclerView);
        filterSpinner = findViewById(R.id.filterSpinner);
        Button addButton = findViewById(R.id.addButton);

        // Use a linear layout so items appear in a vertical list
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Categories shown in the filter spinner
        String[] categories = {"All", "Electronics", "Pets", "Wallets", "Keys", "Documents"};

        // Adapter that displays the category list inside the spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );

        // Attach the category list to the spinner
        filterSpinner.setAdapter(spinnerAdapter);

        // Set the default selection after the spinner has been attached
        filterSpinner.post(() -> {
            spinnerInitialized = true;
            filterSpinner.setSelection(0);
        });

        // Handle category selection changes
        filterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                // Save the selected category so it can be reused after returning from another screen
                currentFilter = categories[position];

                // Prevent the first automatic spinner callback from triggering unnecessary loading
                if (spinnerInitialized) {
                    loadItems(currentFilter);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Default to showing all items if nothing is selected
                currentFilter = "All";
            }
        });

        // Open the AddItemActivity when the user taps the add button
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddItemActivity.class);
            addItemLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Reload the list whenever the main screen becomes visible again
        // This ensures deleted or newly added items are reflected immediately
        loadItems(currentFilter);
    }

    /**
     * Loads items from SQLite and displays them in the RecyclerView.
     *
     * @param category the category filter to apply, or "All" for no filter
     */
    private void loadItems(String category) {
        // Choose the correct database query depending on the selected filter
        if (category == null || category.equals("All")) {
            adapter = new ItemAdapter(this, dbHelper.getAllItems());
        } else {
            adapter = new ItemAdapter(this, dbHelper.getItemsByCategory(category));
        }

        // Apply the adapter to the RecyclerView so the list updates on screen
        recyclerView.setAdapter(adapter);
    }
}