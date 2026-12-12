// Author: Mawabo Kounou, Lipemlidjob Mbock, Angoni Barbine, Bwam Louis (Team 9) | Part: share
package com.team9.mawabokounou_lipemlidjobmbock_angonibarbine_bwamlouis;

import com.team8.tangwantracy_nchangprince.SummaryData;
import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.util.Locale;

/**
 * Shares information outside the app (requirement 9).
 * Email and WhatsApp open the person's own mail / WhatsApp with the text already written.
 * (A web link cannot attach a file, so the app also opens the folder containing the PDF to attach it.)
 */
public class ShareService {

    public String buildSummaryText(SummaryData s, double profit) {
        return String.format(Locale.US,
                "Warehouse summary%nRevenue: %.2f%nProfit: %.2f%nUnits sold: %d%nStock value (cost): %.2f%n"
                        + "Products running low: %d",
                s.revenue, profit, s.unitsSold, s.stockValueCost, s.lowStockCount);
    }

    /** @return null if OK, otherwise a message explaining the problem */
    public String shareByEmail(String subject, String body) {
        return open("mailto:?subject=" + enc(subject) + "&body=" + enc(body), Desktop.Action.MAIL);
    }

    public String shareByWhatsApp(String text) {
        return open("https://wa.me/?text=" + enc(text), Desktop.Action.BROWSE);
    }

    /** Opens the folder that contains the file so the user can attach it. */
    public String revealFile(File file) {
        try {
            if (!Desktop.isDesktopSupported()) {
                return "Opening folders is not supported on this computer.";
            }
            Desktop.getDesktop().open(file.getAbsoluteFile().getParentFile());
            return null;
        } catch (Exception e) {
            return "Could not open the folder: " + e.getMessage();
        }
    }

    private String open(String uri, Desktop.Action action) {
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(action)) {
                return "This action is not supported on this computer.";
            }
            if (action == Desktop.Action.MAIL) {
                Desktop.getDesktop().mail(new URI(uri));
            } else {
                Desktop.getDesktop().browse(new URI(uri));
            }
            return null;
        } catch (Exception e) {
            return "Could not open: " + e.getMessage();
        }
    }

    private static String enc(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return s;
        }
    }
}
