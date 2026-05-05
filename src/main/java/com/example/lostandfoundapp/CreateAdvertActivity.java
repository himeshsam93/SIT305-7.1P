package com.example.lostandfoundapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateAdvertActivity extends AppCompatActivity {

    EditText etName, etPhone,
            etDescription,
            etDate,
            etLocation;

    RadioButton rbLost;

    Spinner spinnerCategory;

    Button btnSave, btnImage;

    ImageView imageView;

    DBHelper dbHelper;

    Uri imageUri;

    private static final int PICK_IMAGE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_create_advert);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etLocation = findViewById(R.id.etLocation);

        rbLost = findViewById(R.id.rbLost);

        spinnerCategory = findViewById(R.id.spinnerCategory);

        btnSave = findViewById(R.id.btnSave);
        btnImage = findViewById(R.id.btnImage);

        imageView = findViewById(R.id.imageView);

        dbHelper = new DBHelper(this);

        String[] categories = {
                "Electronics",
                "Pets",
                "Wallets",
                "Keys",
                "Documents"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        categories
                );

        spinnerCategory.setAdapter(adapter);

        btnImage.setOnClickListener(v -> {

            Intent gallery = new Intent(
                    Intent.ACTION_PICK,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            );

            startActivityForResult(gallery, PICK_IMAGE);
        });

        btnSave.setOnClickListener(v -> {

            String type =
                    rbLost.isChecked() ? "Lost" : "Found";

            String timestamp =
                    new SimpleDateFormat(
                            "dd/MM/yyyy HH:mm",
                            Locale.getDefault()
                    ).format(new Date());

            String imagePath = "";

            if(imageUri != null) {

                imagePath = imageUri.toString();
            }

            boolean inserted = dbHelper.insertItem(
                    type,
                    etName.getText().toString(),
                    etPhone.getText().toString(),
                    etDescription.getText().toString(),
                    etDate.getText().toString(),
                    etLocation.getText().toString(),
                    spinnerCategory.getSelectedItem().toString(),
                    imagePath,
                    timestamp
            );

            if(inserted) {

                Toast.makeText(this,
                        "Advert Saved",
                        Toast.LENGTH_SHORT).show();

                finish();
            }
            else {

                Toast.makeText(this,
                        "Failed",
                        Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    @Nullable Intent data) {

        super.onActivityResult(requestCode,
                resultCode,
                data);

        if(requestCode == CreateAdvertActivity.PICK_IMAGE &&
                resultCode == RESULT_OK &&
                data != null) {

            imageUri = data.getData();

            imageView.setImageURI(imageUri);
        }
    }
}