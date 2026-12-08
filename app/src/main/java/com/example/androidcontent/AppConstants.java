package com.example.androidcontent;

import android.net.Uri;
import android.provider.MediaStore;

public final class AppConstants {

    public static final Uri PHOTO_URI =
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
    public static final int REQUEST_PHOTO_PERMISSION = 101;
    public static final int THUMBNAIL_SIZE = 320;
    public static final int PREVIEW_SIZE = 1080;

    private AppConstants() {
    }
}
