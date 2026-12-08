package com.example.androidcontent;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.util.Size;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private Button btnLoadPhotos;
    private Button btnChangeAccess;
    private TextView tvStatus;
    private GridView gridPhotos;

    private PhotoAdapter photoAdapter;
    private PhotoDataSource photoDataSource;
    private final ExecutorService dataExecutor = Executors.newSingleThreadExecutor();
    private boolean loadingPhotos;
    private boolean reloadPending;
    private AlertDialog previewDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupInsets();
        initViews();
        initData();
        setupEvents();
    }

    private void setupInsets() {
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
    }

    private void initViews() {
        btnLoadPhotos = findViewById(R.id.btnLoadPhotos);
        btnChangeAccess = findViewById(R.id.btnChangeAccess);
        tvStatus = findViewById(R.id.tvStatus);
        gridPhotos = findViewById(R.id.gridPhotos);
    }

    private void initData() {
        photoDataSource = new PhotoDataSource(getContentResolver());
        photoAdapter = new PhotoAdapter(this);
        gridPhotos.setAdapter(photoAdapter);
    }

    private void setupEvents() {
        btnLoadPhotos.setOnClickListener(view -> {
            if (hasPhotoAccess()) {
                loadPhotos();
            } else {
                requestPhotoAccess();
            }
        });

        btnChangeAccess.setOnClickListener(view -> requestPhotoAccess());

        gridPhotos.setOnItemClickListener((parent, view, position, id) ->
                showPhoto(photoAdapter.getItem(position)));
    }

    private boolean hasPermission(String permission) {
        return ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasFullPhotoAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return hasPermission(Manifest.permission.READ_MEDIA_IMAGES);
        }
        return hasPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
    }

    private boolean hasPhotoAccess() {
        return hasFullPhotoAccess()
                || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                && hasPermission(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED));
    }

    private void requestPhotoAccess() {
        String[] permissions;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            permissions = new String[]{
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            };
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{Manifest.permission.READ_MEDIA_IMAGES};
        } else {
            permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
        }

        requestPermissions(permissions, AppConstants.REQUEST_PHOTO_PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == AppConstants.REQUEST_PHOTO_PERMISSION) {
            refreshPhotoAccess();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPhotoAccess();
    }

    private void refreshPhotoAccess() {
        boolean partialAccess = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                && hasPhotoAccess() && !hasFullPhotoAccess();
        btnChangeAccess.setVisibility(partialAccess ? View.VISIBLE : View.GONE);

        if (hasPhotoAccess()) {
            loadPhotos();
        } else {
            photoAdapter.setPhotos(new ArrayList<>());
            tvStatus.setText(R.string.permission_needed);
        }
    }

    private void loadPhotos() {
        if (loadingPhotos) {
            reloadPending = true;
            return;
        }

        loadingPhotos = true;
        btnLoadPhotos.setEnabled(false);
        btnChangeAccess.setEnabled(false);
        photoAdapter.setPhotos(new ArrayList<>());
        tvStatus.setText(R.string.loading_photos);

        // Không truy vấn thư viện ảnh trên luồng giao diện.
        dataExecutor.execute(() -> {
            try {
                ArrayList<Photo> photos = photoDataSource.getPhotos();
                runOnUiThread(() -> displayPhotos(photos));
            } catch (RuntimeException exception) {
                runOnUiThread(() -> showLoadError());
            }
        });
    }

    private void displayPhotos(ArrayList<Photo> photos) {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        if (!hasPhotoAccess()) {
            photoAdapter.setPhotos(new ArrayList<>());
            tvStatus.setText(R.string.permission_needed);
        } else {
            photoAdapter.setPhotos(photos);
            if (photos.isEmpty()) {
                tvStatus.setText(R.string.no_photos);
            } else if (hasFullPhotoAccess()) {
                tvStatus.setText(getString(R.string.photo_count, photos.size()));
            } else {
                tvStatus.setText(getString(R.string.partial_photo_count, photos.size()));
            }
        }

        finishLoading();
    }

    private void showLoadError() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        photoAdapter.setPhotos(new ArrayList<>());
        tvStatus.setText(hasPhotoAccess() ? R.string.load_error : R.string.permission_needed);
        finishLoading();
    }

    private void finishLoading() {
        loadingPhotos = false;
        btnLoadPhotos.setEnabled(true);
        btnChangeAccess.setEnabled(true);

        if (reloadPending) {
            reloadPending = false;
            if (hasPhotoAccess()) {
                loadPhotos();
            }
        }
    }

    private void showPhoto(Photo photo) {
        View previewView = getLayoutInflater().inflate(R.layout.dialog_photo, null);
        ImageView imgPreview = previewView.findViewById(R.id.imgPreview);
        TextView tvPreviewStatus = previewView.findViewById(R.id.tvPreviewStatus);

        if (previewDialog != null) {
            previewDialog.dismiss();
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(photo.getName())
                .setView(previewView)
                .setPositiveButton(R.string.close, null)
                .create();

        previewDialog = dialog;
        dialog.show();

        dataExecutor.execute(() -> {
            try {
                Bitmap bitmap = getContentResolver().loadThumbnail(
                        photo.getUri(),
                        new Size(AppConstants.PREVIEW_SIZE, AppConstants.PREVIEW_SIZE),
                        null);

                runOnUiThread(() -> {
                    if (!isDestroyed() && dialog.isShowing()) {
                        imgPreview.setImageBitmap(bitmap);
                        tvPreviewStatus.setVisibility(View.GONE);
                    }
                });
            } catch (IOException | SecurityException exception) {
                runOnUiThread(() -> {
                    if (!isDestroyed() && dialog.isShowing()) {
                        tvPreviewStatus.setText(R.string.preview_error);
                    }
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (previewDialog != null) {
            previewDialog.dismiss();
        }
        photoAdapter.release();
        dataExecutor.shutdownNow();
        super.onDestroy();
    }
}
