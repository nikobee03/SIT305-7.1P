package com.example.lostandfound;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {

    // Database helper used to store the new lost/found item in SQLite
    private DatabaseHelper dbHelper;

    // Holds the image selected by the user from gallery/photos
    private Uri selectedImageUri;

    // ImageView that shows a preview of the selected image on screen
    private ImageView previewImage;

    // Launches the system image picker and waits for the result
    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                // Check that the user picked an image successfully
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Get the image URI from the returned intent
                    selectedImageUri = result.getData().getData();

                    // Show the selected image in the preview area
                    if (selectedImageUri != null) {
                        previewImage.setImageURI(selectedImageUri);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        // Create the SQLite helper instance
        dbHelper = new DatabaseHelper(this);

        // Connect Java variables to the XML views
        RadioGroup typeGroup = findViewById(R.id.typeGroup);
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        EditText nameInput = findViewById(R.id.nameInput);
        EditText phoneInput = findViewById(R.id.phoneInput);
        EditText descInput = findViewById(R.id.descInput);
        EditText locationInput = findViewById(R.id.locationInput);
        Button imageButton = findViewById(R.id.imageButton);
        Button saveButton = findViewById(R.id.saveButton);
        previewImage = findViewById(R.id.previewImage);

        // Create the list of categories shown in the spinner
        String[] categories = {"Electronics", "Pets", "Wallets", "Keys", "Documents"};

        // Create an adapter to display the category list in the spinner
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );

        // Attach the adapter to the spinner so users can choose a category
        categorySpinner.setAdapter(categoryAdapter);

        // Open the image picker when the user taps the upload button
        imageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // Save the item when the user taps the save button
        saveButton.setOnClickListener(v -> {
            // Determine whether the item is Lost or Found based on the selected radio button
            String type = typeGroup.getCheckedRadioButtonId() == R.id.radioLost ? "Lost" : "Found";

            // Get the selected category from the spinner
            String category = categorySpinner.getSelectedItem().toString();

            // Read and trim all text fields
            String name = nameInput.getText().toString().trim();
            String phone = phoneInput.getText().toString().trim();
            String desc = descInput.getText().toString().trim();
            String location = locationInput.getText().toString().trim();

            // Generate the current date and time for the post timestamp
            String datetime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

            // Validate the form to make sure required fields are filled in
            if (name.isEmpty() || phone.isEmpty() || desc.isEmpty() || location.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Please complete all fields and select an image", Toast.LENGTH_SHORT).show();
                return;
            }

            // Copy the selected image into the app's internal storage
            String localPath = saveImageToInternalStorage(selectedImageUri);

            // If the image could not be saved, show an error and stop
            if (localPath == null) {
                Toast.makeText(this, "Could not save image", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save all item details into the SQLite database
            dbHelper.insertItem(type, category, name, phone, desc, datetime, location, localPath);

            // Confirm success to the user
            Toast.makeText(this, "Item saved", Toast.LENGTH_SHORT).show();

            // Return a success result to the previous activity
            setResult(RESULT_OK);

            // Close this screen and return to the main list
            finish();
        });
    }

    /**
     * Copies the selected image from its URI into the app's internal storage.
     * This is needed because some gallery URIs cannot be accessed later directly.
     *
     * @param uri the image URI selected by the user
     * @return the local file path, or null if saving fails
     */
    private String saveImageToInternalStorage(Uri uri) {
        try {
            // Open an input stream to read the selected image data
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;

            // Create a unique file name using the current time
            String fileName = "img_" + System.currentTimeMillis() + ".jpg";

            // Save the copied image inside the app's private files directory
            File file = new File(getFilesDir(), fileName);

            // Create an output stream to write the image bytes into the new file
            FileOutputStream outputStream = new FileOutputStream(file);

            // Read the image in chunks and write it to internal storage
            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            // Make sure all data is written correctly
            outputStream.flush();

            // Close streams to free resources
            outputStream.close();
            inputStream.close();

            // Return the local file path so it can be stored in SQLite
            return file.getAbsolutePath();

        } catch (Exception e) {
            // Return null if anything goes wrong during file copying
            return null;
        }
    }
}