package com.example.androidcontent;

import android.net.Uri;

public class Photo {

    private final long id;
    private final String name;
    private final Uri uri;

    public Photo(long id, String name, Uri uri) {
        this.id = id;
        this.name = name;
        this.uri = uri;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Uri getUri() {
        return uri;
    }
}
