// Author: Mballa Ndzana (Team 11) | Part: ui
package com.team11.mballandzana;

import com.team11.djoumessikeo.UiUtil;

import com.team11.mballandzana.AppContext;
import com.team8.tangwantracy_nchangprince.SummaryData;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** PDF report + sharing by email / WhatsApp. */
public class ReportPanel extends JPanel {
    private final JTextArea summaryText = new JTextArea();
    private File lastPdf;

    public ReportPanel() {
        setLayout(new BorderLayout(8, 8));
        summaryText.setEditable(false);
        summaryText.setLineWrap(true);
        summaryText.setWrapStyleWord(true);
        summaryText.setFont(summaryText.getFont().deriveFont(14f));
        add(new JScrollPane(summaryText), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton pdfBtn = new JButton("Generate PDF report");
        JButton emailBtn = new JButton("Share by email");
        JButton waBtn = new JButton("Share on WhatsApp");
        JButton folderBtn = new JButton("Open PDF folder");
        buttons.add(pdfBtn);
        buttons.add(emailBtn);
        buttons.add(waBtn);
        buttons.add(folderBtn);
        add(buttons, BorderLayout.SOUTH);

        pdfBtn.addActionListener(e -> generatePdf());
        emailBtn.addActionListener(e -> report(AppContext.share.shareByEmail("Warehouse report", fullText())));
        waBtn.addActionListener(e -> report(AppContext.share.shareByWhatsApp(fullText())));
        folderBtn.addActionListener(e -> {
            if (lastPdf == null) {
                UiUtil.error(this, "Generate the PDF first.");
            } else {
                report(AppContext.share.revealFile(lastPdf));
            }
        });
    }

    private String fullText() {
        SummaryData s = AppContext.summary.compute();
        String text = AppContext.share.buildSummaryText(s, AppContext.profit.totalProfit());
        if (lastPdf != null) {
            text += "\nFull report: " + lastPdf.getName() + " (attach the PDF)";
        }
        return text;
    }

    private void report(String problem) {
        if (problem != null) {
            UiUtil.error(this, problem);
        }
    }

    public void refresh() {
        summaryText.setText(fullText());
    }

    private void generatePdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("warehouse_report.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getParentFile(), f.getName() + ".pdf");
        }
        try {
            AppContext.report.generate(f, AppContext.auth.currentUsername());
            lastPdf = f;
            refresh();
            UiUtil.info(this, "PDF saved:\n" + f.getAbsolutePath());
        } catch (Exception ex) {
            UiUtil.error(this, "Could not create the PDF: " + ex.getMessage());
        }
    }
}
