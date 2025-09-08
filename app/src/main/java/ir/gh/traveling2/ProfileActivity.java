package ir.gh.traveling2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.imageview.ShapeableImageView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProfileActivity extends AppCompatActivity {

    private ShapeableImageView ivProfilePicture;
    private EditText etFirstName, etLastName, etPhone, etNote;
    private Button btnSave;
    private SharedPreferences preferences;

    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ivProfilePicture = findViewById(R.id.ivProfilePicture);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etPhone = findViewById(R.id.etPhone);
        etNote = findViewById(R.id.etNote);
        btnSave = findViewById(R.id.btnSave);

        preferences = getSharedPreferences("user_profile", MODE_PRIVATE);

        // لود اطلاعات ذخیره شده
        etFirstName.setText(preferences.getString("first_name", ""));
        etLastName.setText(preferences.getString("last_name", ""));
        etPhone.setText(preferences.getString("phone", ""));
        etNote.setText(preferences.getString("note", ""));

        // لود عکس پروفایل ذخیره شده
        String imageBase64 = preferences.getString("profile_image", null);
        if (imageBase64 != null) {
            byte[] decodedBytes = Base64.decode(imageBase64, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            ivProfilePicture.setImageBitmap(bitmap);
        }

        // راه‌اندازی ActivityResultLauncher برای انتخاب عکس
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) setProfileImage(uri);
                }
        );

        // کلیک روی عکس پروفایل
        ivProfilePicture.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // دکمه ذخیره
        btnSave.setOnClickListener(v -> {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("first_name", etFirstName.getText().toString());
            editor.putString("last_name", etLastName.getText().toString());
            editor.putString("phone", etPhone.getText().toString());
            editor.putString("note", etNote.getText().toString());
            editor.apply();

            Toast.makeText(ProfileActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
        });
    }

    private void setProfileImage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ivProfilePicture.setImageBitmap(bitmap);

            // تبدیل به Base64 و ذخیره در SharedPreferences
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            String encodedImage = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("profile_image", encodedImage);
            editor.apply();

            Toast.makeText(this, "Profile picture updated!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }
}
