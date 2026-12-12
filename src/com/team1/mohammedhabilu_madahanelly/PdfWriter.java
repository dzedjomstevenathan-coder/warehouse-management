// Author: Mohammed Habilu, Madaha Nelly (Team 1) | Part: pdf
package com.team1.mohammedhabilu_madahanelly;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

/**
 * A tiny PDF writer built with plain Java (no library). Supports pages, text, lines and JPEG images.
 * Coordinates are in points; (0,0) is the BOTTOM-LEFT of an A4 page (595 x 842).
 */
public class PdfWriter {
    public static final int PAGE_W = 595;
    public static final int PAGE_H = 842;

    private static class Img {
        byte[] jpeg;
        int w;
        int h;
    }

    private static class Page {
        StringBuilder content = new StringBuilder();
        List<Img> images = new ArrayList<>();
    }

    private final List<Page> pages = new ArrayList<>();
    private Page current;

    public void newPage() {
        current = new Page();
        pages.add(current);
    }

    private static String f(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    /** Escapes special characters; non-Latin characters become '?'. */
    private static String esc(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c < 32 || c > 255) {
                sb.append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public void text(double x, double y, int size, boolean bold, String s) {
        current.content.append("BT /F").append(bold ? 2 : 1).append(' ').append(size)
                .append(" Tf ").append(f(x)).append(' ').append(f(y)).append(" Td (")
                .append(esc(s)).append(") Tj ET\n");
    }

    public void line(double x1, double y1, double x2, double y2) {
        current.content.append("0.6 G 0.8 w ").append(f(x1)).append(' ').append(f(y1)).append(" m ")
                .append(f(x2)).append(' ').append(f(y2)).append(" l S 0 G\n");
    }

    public void image(BufferedImage src, double x, double y, double w, double h) throws IOException {
        BufferedImage rgb = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        rgb.getGraphics().drawImage(src, 0, 0, java.awt.Color.WHITE, null);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(rgb, "jpg", bos);
        Img img = new Img();
        img.jpeg = bos.toByteArray();
        img.w = rgb.getWidth();
        img.h = rgb.getHeight();
        current.images.add(img);
        current.content.append("q ").append(f(w)).append(" 0 0 ").append(f(h)).append(' ')
                .append(f(x)).append(' ').append(f(y)).append(" cm /Im").append(current.images.size())
                .append(" Do Q\n");
    }

    public void save(File file) throws IOException {
        if (pages.isEmpty()) {
            newPage();
        }
        // pass 1: give every object a number
        int next = 5; // 1 catalog, 2 page tree, 3 font, 4 bold font
        int[] pageId = new int[pages.size()];
        int[] contentId = new int[pages.size()];
        int[][] imgId = new int[pages.size()][];
        for (int i = 0; i < pages.size(); i++) {
            pageId[i] = next++;
            contentId[i] = next++;
            imgId[i] = new int[pages.get(i).images.size()];
            for (int j = 0; j < imgId[i].length; j++) {
                imgId[i][j] = next++;
            }
        }
        int total = next - 1;

        // pass 2: write objects in numeric order and remember where each one starts
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int[] offset = new int[total + 1];
        write(out, "%PDF-1.4\n");

        offset[1] = out.size();
        write(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        for (int id : pageId) {
            kids.append(id).append(" 0 R ");
        }
        offset[2] = out.size();
        write(out, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + pages.size() + " >>\nendobj\n");

        offset[3] = out.size();
        write(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");
        offset[4] = out.size();
        write(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        for (int i = 0; i < pages.size(); i++) {
            Page p = pages.get(i);
            StringBuilder xobj = new StringBuilder();
            for (int j = 0; j < imgId[i].length; j++) {
                xobj.append("/Im").append(j + 1).append(' ').append(imgId[i][j]).append(" 0 R ");
            }
            offset[pageId[i]] = out.size();
            write(out, pageId[i] + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PAGE_W + " " + PAGE_H
                    + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> /XObject << " + xobj
                    + ">> >> /Contents " + contentId[i] + " 0 R >>\nendobj\n");

            byte[] body = p.content.toString().getBytes(StandardCharsets.ISO_8859_1);
            offset[contentId[i]] = out.size();
            write(out, contentId[i] + " 0 obj\n<< /Length " + body.length + " >>\nstream\n");
            out.write(body);
            write(out, "\nendstream\nendobj\n");

            for (int j = 0; j < imgId[i].length; j++) {
                Img img = p.images.get(j);
                offset[imgId[i][j]] = out.size();
                write(out, imgId[i][j] + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + img.w + " /Height "
                        + img.h + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length "
                        + img.jpeg.length + " >>\nstream\n");
                out.write(img.jpeg);
                write(out, "\nendstream\nendobj\n");
            }
        }

        int xref = out.size();
        StringBuilder x = new StringBuilder("xref\n0 " + (total + 1) + "\n0000000000 65535 f \n");
        for (int i = 1; i <= total; i++) {
            x.append(String.format(Locale.US, "%010d 00000 n \n", offset[i]));
        }
        x.append("trailer\n<< /Size ").append(total + 1).append(" /Root 1 0 R >>\nstartxref\n")
                .append(xref).append("\n%%EOF\n");
        write(out, x.toString());

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(out.toByteArray());
        }
    }

    private static void write(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}
