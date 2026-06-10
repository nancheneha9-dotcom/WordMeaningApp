package com.example.wordmeaningapp.utils;

import android.content.Context;
import android.net.Uri;

import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

public class FileUtils {

    public static String extractText(Context context, Uri uri) {
        String mimeType = context.getContentResolver().getType(uri);
        if (mimeType == null) mimeType = "";

        try (InputStream inputStream = context.getContentResolver().openInputStream(uri)) {
            if (inputStream == null) return "Could not open file.";

            if (mimeType.equals("text/plain")) {
                return readTextFile(inputStream);
            } else if (mimeType.equals("application/pdf")) {
                return readPdfFile(context, inputStream);
            } else if (mimeType.contains("wordprocessingml")
                    || mimeType.equals("application/msword")) {
                return readDocxFile(inputStream);
            } else {
                // Fallback: try reading as plain text
                return readTextFile(inputStream);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error reading file: " + e.getMessage();
        }
    }

    private static String readTextFile(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        return sb.toString();
    }

    private static String readPdfFile(Context context, InputStream is) throws Exception {
        PDFBoxResourceLoader.init(context);
        PDDocument document = PDDocument.load(is);
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text;
    }

    private static String readDocxFile(InputStream is) throws Exception {
        XWPFDocument document = new XWPFDocument(is);
        StringBuilder sb = new StringBuilder();
        List<XWPFParagraph> paragraphs = document.getParagraphs();
        for (XWPFParagraph para : paragraphs) {
            sb.append(para.getText()).append("\n");
        }
        document.close();
        return sb.toString();
    }
}