package com.team2.pos.ui.common;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;

import androidx.core.content.FileProvider;

import com.team2.pos.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Creates PDF / CSV files from plain text and shares them (proposal 6.4 and 6.6).
 * Files go to cache/shared/ (see res/xml/file_paths.xml) and are handed to the Android share sheet.
 */
public final class Files {
    private Files() {}

    /** Writes text as a monospaced PDF (A6-ish width for receipts, A4 for reports). Returns the file. */
    public static File writePdf(Context context, String fileName, String text, boolean wide) throws IOException {
        int pageWidth = wide ? 595 : 300;
        int pageHeight = wide ? 842 : 600;
        int margin = 24;
        float textSize = wide ? 10f : 9f;

        Paint paint = new Paint();
        paint.setTypeface(Typeface.MONOSPACE);
        paint.setTextSize(textSize);
        float lineHeight = textSize * 1.4f;

        PdfDocument pdf = new PdfDocument();
        String[] lines = text.split("\n");
        int pageNumber = 1;
        int index = 0;
        while (index < lines.length) {
            PdfDocument.Page page = pdf.startPage(
                    new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber++).create());
            float y = margin;
            while (index < lines.length && y < pageHeight - margin) {
                page.getCanvas().drawText(lines[index++], margin, y, paint);
                y += lineHeight;
            }
            pdf.finishPage(page);
        }

        File file = newSharedFile(context, fileName);
        try (OutputStream out = new FileOutputStream(file)) {
            pdf.writeTo(out);
        } finally {
            pdf.close();
        }
        return file;
    }

    /** Writes a UTF-8 text file (used for CSV). */
    public static File writeText(Context context, String fileName, String content) throws IOException {
        File file = newSharedFile(context, fileName);
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    /** Opens the Android share sheet for a file created by this class. */
    public static void share(Context context, File file, String mimeType) {
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType(mimeType);
        send.putExtra(Intent.EXTRA_STREAM, uri);
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_via)));
    }

    private static File newSharedFile(Context context, String fileName) throws IOException {
        File dir = new File(context.getCacheDir(), "shared");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Cannot create " + dir);
        }
        return new File(dir, fileName);
    }
}
