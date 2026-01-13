package edu.univ.erp.util;

import java.io.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;

public class TranscriptExporter {

    /**
     * Export content to CSV file
     * @param path Output file path (e.g., "transcript.csv")
     * @param content CSV formatted content
     * @throws IOException if file cannot be written
     */
    public static void exportCsv(String path, String content) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }
        if (content == null) {
            content = "";
        }

        File file = new File(path);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println(content);
            System.out.println("✅ CSV exported successfully: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("❌ Failed to export CSV: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Export content to PDF file
     * @param path Output file path (e.g., "transcript.pdf")
     * @param content Text content (supports multiple lines with \n)
     * @throws IOException if file cannot be written
     */
    public static void exportPdf(String path, String content) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }
        if (content == null) {
            content = "";
        }

        File file = new File(path);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        PDDocument doc = null;
        PDPageContentStream cs = null;

        try {
            doc = new PDDocument();
            PDPage page = new PDPage();
            doc.addPage(page);

            cs = new PDPageContentStream(doc, page);
            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA, 12);
            cs.setLeading(15f); // Line spacing
            cs.newLineAtOffset(50, 750); // Starting position

            String[] lines = content.split("\n");
            float yPosition = 750;
            int pageHeight = 750;
            int bottomMargin = 50;

            for (String line : lines) {
                // Check if we need a new page
                if (yPosition < bottomMargin) {
                    cs.endText();
                    cs.close();
                    
                    page = new PDPage();
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA, 12);
                    cs.setLeading(15f);
                    yPosition = 750;
                    cs.newLineAtOffset(50, yPosition);
                }

                // Handle special characters that might cause issues
                String sanitizedLine = line.replace("\t", "    ")
                                          .replace("\r", "");
                
                cs.showText(sanitizedLine);
                cs.newLineAtOffset(0, -15);
                yPosition -= 15;
            }

            cs.endText();
            cs.close();
            cs = null; // Mark as closed

            doc.save(file);
            System.out.println("✅ PDF exported successfully: " + file.getAbsolutePath());

        } catch (IOException e) {
            System.err.println("❌ Failed to export PDF: " + e.getMessage());
            throw e;
        } finally {
            if (cs != null) {
                try {
                    cs.close();
                } catch (IOException e) {
                    System.err.println("Error closing content stream: " + e.getMessage());
                }
            }
            if (doc != null) {
                try {
                    doc.close();
                } catch (IOException e) {
                    System.err.println("Error closing document: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Generate sample transcript content
     */
    public static String generateSampleTranscript(String studentName, String rollNo) {
        StringBuilder sb = new StringBuilder();
        sb.append("==============================================\n");
        sb.append("           UNIVERSITY TRANSCRIPT              \n");
        sb.append("==============================================\n\n");
        sb.append("Student Name: ").append(studentName).append("\n");
        sb.append("Roll Number:  ").append(rollNo).append("\n");
        sb.append("Program:      Bachelor of Technology\n");
        sb.append("Department:   Computer Science\n\n");
        sb.append("----------------------------------------------\n");
        sb.append("Semester 1 - Fall 2023\n");
        sb.append("----------------------------------------------\n");
        sb.append("CS101  Programming Fundamentals     A   4.0\n");
        sb.append("MA101  Calculus I                   A-  3.7\n");
        sb.append("PH101  Physics I                    B+  3.3\n");
        sb.append("EN101  English Communication        A   4.0\n\n");
        sb.append("Semester GPA: 3.75\n");
        sb.append("Cumulative GPA: 3.75\n\n");
        sb.append("----------------------------------------------\n");
        sb.append("Semester 2 - Spring 2024\n");
        sb.append("----------------------------------------------\n");
        sb.append("CS102  Data Structures              A   4.0\n");
        sb.append("MA102  Calculus II                  B+  3.3\n");
        sb.append("CS201  Computer Architecture        A-  3.7\n");
        sb.append("HU101  Social Sciences              B   3.0\n\n");
        sb.append("Semester GPA: 3.50\n");
        sb.append("Cumulative GPA: 3.62\n\n");
        sb.append("==============================================\n");
        sb.append("Date: ").append(java.time.LocalDate.now()).append("\n");
        sb.append("==============================================\n");
        
        return sb.toString();
    }

    /**
     * Generate CSV format transcript
     */
    public static String generateCsvTranscript(String studentName, String rollNo) {
        StringBuilder csv = new StringBuilder();
        csv.append("Student Name,Roll Number,Course Code,Course Name,Grade,Credits\n");
        csv.append(studentName).append(",").append(rollNo).append(",CS101,Programming Fundamentals,A,4.0\n");
        csv.append(studentName).append(",").append(rollNo).append(",MA101,Calculus I,A-,3.7\n");
        csv.append(studentName).append(",").append(rollNo).append(",PH101,Physics I,B+,3.3\n");
        csv.append(studentName).append(",").append(rollNo).append(",EN101,English Communication,A,4.0\n");
        csv.append(studentName).append(",").append(rollNo).append(",CS102,Data Structures,A,4.0\n");
        csv.append(studentName).append(",").append(rollNo).append(",MA102,Calculus II,B+,3.3\n");
        csv.append(studentName).append(",").append(rollNo).append(",CS201,Computer Architecture,A-,3.7\n");
        csv.append(studentName).append(",").append(rollNo).append(",HU101,Social Sciences,B,3.0\n");
        
        return csv.toString();
    }

    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        try {
            System.out.println("🎓 University Transcript Exporter\n");

            // Test data
            String studentName = "John Doe";
            String rollNo = "CS2024001";

            // Generate content
            String pdfContent = generateSampleTranscript(studentName, rollNo);
            String csvContent = generateCsvTranscript(studentName, rollNo);

            // Create exports directory
            File exportsDir = new File("exports");
            if (!exportsDir.exists()) {
                exportsDir.mkdirs();
            }

            // Export PDF
            String pdfPath = "exports/transcript_" + rollNo + ".pdf";
            System.out.println("📄 Exporting PDF...");
            exportPdf(pdfPath, pdfContent);

            // Export CSV
            String csvPath = "exports/transcript_" + rollNo + ".csv";
            System.out.println("\n📊 Exporting CSV...");
            exportCsv(csvPath, csvContent);

            System.out.println("\n✅ All exports completed successfully!");
            System.out.println("\nFiles created:");
            System.out.println("  - " + new File(pdfPath).getAbsolutePath());
            System.out.println("  - " + new File(csvPath).getAbsolutePath());

        } catch (Exception e) {
            System.err.println("\n❌ Export failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}