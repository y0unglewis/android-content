package com.example.androidcontent;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhotoAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final ContentResolver contentResolver;
    private final ArrayList<Photo> photos = new ArrayList<>();
    private final ExecutorService imageExecutor = Executors.newFixedThreadPool(2);

    public PhotoAdapter(Context context) {
        inflater = LayoutInflater.from(context);
        contentResolver = context.getContentResolver();
    }

    public void setPhotos(ArrayList<Photo> newPhotos) {
        photos.clear();
        photos.addAll(newPhotos);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return photos.size();
    }

    @Override
    public Photo getItem(int position) {
        return photos.get(position);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = inflater.inflate(R.layout.item_photo, parent, false);
        }

        ImageView imgPhoto = itemView.findViewById(R.id.imgPhoto);
        TextView tvPhotoName = itemView.findViewById(R.id.tvPhotoName);
        Photo photo = getItem(position);

        tvPhotoName.setText(photo.getName());
        imgPhoto.setContentDescription(photo.getName());
        imgPhoto.setImageResource(android.R.drawable.ic_menu_gallery);

        // Tag giúp không hiển thị nhầm ảnh khi GridView tái sử dụng View.
        Object requestTag = new Object();
        imgPhoto.setTag(requestTag);

        imageExecutor.execute(() -> {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }

            try {
                Bitmap thumbnail = contentResolver.loadThumbnail(
                        photo.getUri(),
                        new Size(AppConstants.THUMBNAIL_SIZE,
                                AppConstants.THUMBNAIL_SIZE),
                        null);

                imgPhoto.post(() -> {
                    if (imgPhoto.getTag() == requestTag) {
                        imgPhoto.setImageBitmap(thumbnail);
                    }
                });
            } catch (IOException | SecurityException exception) {
                // Giữ ảnh đại diện nếu ảnh đã bị xóa hoặc không còn quyền đọc.
            }
        });

        return itemView;
    }

    public void release() {
        imageExecutor.shutdownNow();
    }
}
