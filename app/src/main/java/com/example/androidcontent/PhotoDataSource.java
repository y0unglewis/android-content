package com.example.androidcontent;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.ArrayList;

public class PhotoDataSource {

    private final ContentResolver contentResolver;

    public PhotoDataSource(ContentResolver contentResolver) {
        this.contentResolver = contentResolver;
    }

    public ArrayList<Photo> getPhotos() {
        ArrayList<Photo> photos = new ArrayList<>();

        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME
        };

        String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";

        // Truy vấn dữ liệu ảnh thông qua Content Provider của Android.
        try (Cursor cursor = contentResolver.query(
                AppConstants.PHOTO_URI, projection, null, null, sortOrder)) {

            if (cursor == null) {
                throw new IllegalStateException("Cannot query MediaStore");
            }

            int idColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Images.Media._ID);
            int nameColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Images.Media.DISPLAY_NAME);

            while (cursor.moveToNext()) {
                long photoId = cursor.getLong(idColumn);
                String photoName = cursor.getString(nameColumn);

                Uri photoUri = ContentUris.withAppendedId(
                        AppConstants.PHOTO_URI, photoId);

                photos.add(new Photo(photoId, photoName, photoUri));
            }
        }

        return photos;
    }
}
