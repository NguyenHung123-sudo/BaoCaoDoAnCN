package com.example.appdemo.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.appdemo.database.DBHelper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.database.Cursor;

public class ExportUtils {

    /**
     * Xuất tất cả giao dịch của userId ra file CSV rồi mở share intent.
     */
    public static void exportCsv(Context context, long userId) {
        DBHelper dbHelper = new DBHelper(context);

        try {
            // Tên file theo thời gian
            String fileName = "chitieu_" + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(new Date()) + ".csv";
            File exportDir = new File(context.getFilesDir(), "exports");
            if (!exportDir.exists()) exportDir.mkdirs();
            File file = new File(exportDir, fileName);

            FileWriter writer = new FileWriter(file);
            // Header CSV
            writer.append("ID,Ngay,Loai,Danh_muc,So_tien,Ghi_chu\n");

            Cursor cursor = dbHelper.getAllTransactionsDesc(userId);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int id       = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String date  = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String type  = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                    String cat   = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                    long amount  = cursor.getLong(cursor.getColumnIndexOrThrow("amount"));
                    int noteCol  = cursor.getColumnIndex("note");
                    String note  = (noteCol >= 0 && !cursor.isNull(noteCol)) ? cursor.getString(noteCol) : "";

                    String typeLabel = "income".equals(type) ? "Thu nhập" : "Chi tiêu";
                    // Escape dấu phẩy trong note
                    note = note.replace(",", ";");

                    writer.append(id + "," + date + "," + typeLabel + "," + cat + "," + amount + "," + note + "\n");
                }
                cursor.close();
            }
            writer.flush();
            writer.close();

            // Share file qua FileProvider
            Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", file);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/csv");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Báo cáo chi tiêu - " + new SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(new Date()));
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(shareIntent, "Xuất báo cáo qua..."));

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Lỗi xuất file: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
