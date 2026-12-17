package com.college.exammanagement.service;

import com.college.exammanagement.dto.HallTicketSubjectDto;
import com.college.exammanagement.entity.Department;
import com.college.exammanagement.entity.ExamTimetable;
import com.college.exammanagement.entity.HallTicket;
import com.college.exammanagement.entity.Student;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfService {

    private static final Color NAVY = new Color(15, 39, 74);
    private static final Color LIGHT_BLUE = new Color(235, 243, 255);
    private static final Color BORDER_GRAY = new Color(190, 205, 224);

    public byte[] generateHallTicketPdf(HallTicket ticket, List<HallTicketSubjectDto> subjects) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 32, 32, 32, 32);
            PdfWriter.getInstance(document, out);
            document.open();

            Font collegeFont = new Font(Font.HELVETICA, 15, Font.BOLD, Color.WHITE);
            Font subHeaderFont = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(215, 232, 255));
            Font titleFont = new Font(Font.HELVETICA, 13, Font.BOLD, NAVY);
            Font labelFont = new Font(Font.HELVETICA, 9.5f, Font.BOLD, NAVY);
            Font valueFont = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, Color.BLACK);
            Font tableHeaderFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            Font tableCellFont = new Font(Font.HELVETICA, 8.8f, Font.NORMAL, Color.BLACK);
            Font smallFont = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, Color.DARK_GRAY);

            // Header Banner with Logo Placeholder
            PdfPTable headerTable = new PdfPTable(new float[]{1.4f, 5.6f});
            headerTable.setWidthPercentage(100);

            PdfPCell logoCell = new PdfPCell();
            logoCell.setBackgroundColor(NAVY);
            logoCell.setBorderColor(NAVY);
            logoCell.setPadding(10);
            logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            Paragraph logoBox = new Paragraph("SVEC\nLOGO", new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE));
            logoBox.setAlignment(Element.ALIGN_CENTER);
            logoCell.addElement(logoBox);
            headerTable.addCell(logoCell);

            PdfPCell collegeCell = new PdfPCell();
            collegeCell.setBackgroundColor(NAVY);
            collegeCell.setBorderColor(NAVY);
            collegeCell.setPadding(10);
            collegeCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            collegeCell.addElement(new Paragraph("SRI VIDYA ENGINEERING COLLEGE (AUTONOMOUS)", collegeFont));
            collegeCell.addElement(new Paragraph("OFFICE OF THE CONTROLLER OF EXAMINATIONS", subHeaderFont));
            collegeCell.addElement(new Paragraph("Digital Examination Hall Ticket - Official Admit Card", subHeaderFont));
            headerTable.addCell(collegeCell);
            document.add(headerTable);

            Paragraph docTitle = new Paragraph("EXAMINATION HALL TICKET", titleFont);
            docTitle.setAlignment(Element.ALIGN_CENTER);
            docTitle.setSpacingBefore(10);
            docTitle.setSpacingAfter(8);
            document.add(docTitle);

            // Student Details + Photo Placeholder
            Student s = ticket.getStudent();
            PdfPTable infoWrapper = new PdfPTable(new float[]{4.8f, 1.4f});
            infoWrapper.setWidthPercentage(100);
            infoWrapper.setSpacingAfter(12);

            PdfPTable detailsTable = new PdfPTable(new float[]{1.7f, 2.5f});
            detailsTable.setWidthPercentage(100);
            addDetailRow(detailsTable, "Hall Ticket No:", ticket.getHallTicketNumber(), labelFont, valueFont);
            addDetailRow(detailsTable, "Register Number:", s.getRegisterNumber(), labelFont, valueFont);
            addDetailRow(detailsTable, "Student Name:", s.getName(), labelFont, valueFont);
            addDetailRow(detailsTable, "Department:", s.getDepartment().getName() + " (" + s.getDepartment().getCode() + ")", labelFont, valueFont);
            addDetailRow(detailsTable, "Semester / Year:", "Semester " + s.getSemester() + " / Year " + s.getYearOfStudy(), labelFont, valueFont);
            addDetailRow(detailsTable, "Examination:", ticket.getExamination().getExamName() + " (" + ticket.getExamination().getAcademicYear() + ")", labelFont, valueFont);
            addDetailRow(detailsTable, "Exam Centre:", ticket.getExamCentre(), labelFont, valueFont);

            PdfPCell leftCell = new PdfPCell(detailsTable);
            leftCell.setBorder(Rectangle.NO_BORDER);
            leftCell.setPaddingRight(8);
            infoWrapper.addCell(leftCell);

            PdfPCell photoCell = new PdfPCell();
            photoCell.setBorderColor(NAVY);
            photoCell.setBorderWidth(1.2f);
            photoCell.setBackgroundColor(LIGHT_BLUE);
            photoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            photoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            photoCell.setPadding(12);
            Paragraph photoText = new Paragraph("AFFIX\nPASSPORT SIZE\nPHOTOGRAPH\n\n(Attested)",
                    new Font(Font.HELVETICA, 8.5f, Font.BOLD, NAVY));
            photoText.setAlignment(Element.ALIGN_CENTER);
            photoCell.addElement(photoText);
            infoWrapper.addCell(photoCell);

            document.add(infoWrapper);

            // Registered Subjects Table
            Paragraph subjTitle = new Paragraph("REGISTERED SUBJECTS & EXAMINATION SCHEDULE", labelFont);
            subjTitle.setSpacingAfter(5);
            document.add(subjTitle);

            PdfPTable subjTable = new PdfPTable(new float[]{1.1f, 2.5f, 1.5f, 1.5f, 1.6f});
            subjTable.setWidthPercentage(100);
            subjTable.setSpacingAfter(14);

            String[] headers = {"Code", "Subject Name", "Date & Day", "Timings", "Venue"};
            for (String h : headers) {
                PdfPCell hc = new PdfPCell(new Phrase(h, tableHeaderFont));
                hc.setBackgroundColor(NAVY);
                hc.setBorderColor(NAVY);
                hc.setPadding(6);
                subjTable.addCell(hc);
            }

            boolean alt = false;
            for (HallTicketSubjectDto sub : subjects) {
                Color bg = alt ? LIGHT_BLUE : Color.WHITE;
                alt = !alt;
                addStyledCell(subjTable, sub.getSubjectCode(), tableCellFont, bg);
                addStyledCell(subjTable, sub.getSubjectName() + " (" + sub.getSubjectType() + ")", tableCellFont, bg);
                addStyledCell(subjTable, sub.getExamDate(), tableCellFont, bg);
                addStyledCell(subjTable, sub.getExamTiming(), tableCellFont, bg);
                addStyledCell(subjTable, sub.getVenue(), tableCellFont, bg);
            }
            document.add(subjTable);

            // Instructions
            Paragraph instrTitle = new Paragraph("INSTRUCTIONS TO CANDIDATES:", labelFont);
            instrTitle.setSpacingAfter(3);
            document.add(instrTitle);
            document.add(new Paragraph("1. Candidates must carry this Hall Ticket and valid College ID Card to the Examination Hall.", smallFont));
            document.add(new Paragraph("2. Candidates should occupy their seats at least 15 minutes before the scheduled start time.", smallFont));
            document.add(new Paragraph("3. Electronic gadgets, smartwatches, and programmable calculators are strictly prohibited.", smallFont));

            // Signatures
            PdfPTable sigTable = new PdfPTable(new float[]{1f, 1f, 1f});
            sigTable.setWidthPercentage(100);
            sigTable.setSpacingBefore(34);

            addSignatureCell(sigTable, "Signature of the Student", labelFont);
            addSignatureCell(sigTable, "Principal / HOD", labelFont);
            addSignatureCell(sigTable, "Controller of Examinations\n(Authorized Signature)", labelFont);
            document.add(sigTable);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate hall ticket PDF: " + e.getMessage(), e);
        }
    }

    public byte[] generateTimetablePdf(Department department, Integer semester, List<ExamTimetable> entries) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
            PdfWriter.getInstance(document, out);
            document.open();

            Font headerFont = new Font(Font.HELVETICA, 14, Font.BOLD, Color.WHITE);
            Font subFont = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(215, 232, 255));
            Font titleFont = new Font(Font.HELVETICA, 12, Font.BOLD, NAVY);
            Font thFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            Font tdFont = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

            PdfPTable banner = new PdfPTable(1);
            banner.setWidthPercentage(100);
            PdfPCell bc = new PdfPCell();
            bc.setBackgroundColor(NAVY);
            bc.setPadding(10);
            bc.addElement(new Paragraph("SRI VIDYA ENGINEERING COLLEGE (AUTONOMOUS)", headerFont));
            bc.addElement(new Paragraph("OFFICE OF THE CONTROLLER OF EXAMINATIONS - OFFICIAL EXAMINATION TIMETABLE", subFont));
            banner.addCell(bc);
            document.add(banner);

            Paragraph title = new Paragraph(
                    "Department: " + department.getName() + " (" + department.getCode() + ")   |   Semester: " + semester,
                    titleFont);
            title.setSpacingBefore(10);
            title.setSpacingAfter(10);
            document.add(title);

            PdfPTable table = new PdfPTable(new float[]{1.2f, 1.1f, 1.1f, 2.5f, 1.4f, 1.3f, 1.5f});
            table.setWidthPercentage(100);

            String[] headers = {"Date", "Day", "Subject Code", "Subject Name", "Timings", "Session", "Venue"};
            for (String h : headers) {
                PdfPCell hc = new PdfPCell(new Phrase(h, thFont));
                hc.setBackgroundColor(NAVY);
                hc.setBorderColor(NAVY);
                hc.setPadding(6);
                table.addCell(hc);
            }

            DateTimeFormatter df = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
            DateTimeFormatter tf = DateTimeFormatter.ofPattern("hh:mm a");

            boolean alt = false;
            for (ExamTimetable t : entries) {
                Color bg = alt ? LIGHT_BLUE : Color.WHITE;
                alt = !alt;
                addStyledCell(table, t.getExamDate().format(df), tdFont, bg);
                addStyledCell(table, t.getDayOfWeek(), tdFont, bg);
                addStyledCell(table, t.getSubject().getSubjectCode(), tdFont, bg);
                addStyledCell(table, t.getSubject().getSubjectName(), tdFont, bg);
                addStyledCell(table, t.getStartTime().format(tf) + " - " + t.getEndTime().format(tf), tdFont, bg);
                addStyledCell(table, t.getSessionName(), tdFont, bg);
                addStyledCell(table, t.getVenue(), tdFont, bg);
            }

            document.add(table);

            Paragraph footer = new Paragraph("Generated by Digital Examination Registration & Management System",
                    new Font(Font.HELVETICA, 8.5f, Font.ITALIC, Color.GRAY));
            footer.setSpacingBefore(16);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate timetable PDF: " + e.getMessage(), e);
        }
    }

    private void addDetailRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        c1.setBackgroundColor(LIGHT_BLUE);
        c1.setBorderColor(BORDER_GRAY);
        c1.setPadding(5);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(value != null ? value : "-", valueFont));
        c2.setBorderColor(BORDER_GRAY);
        c2.setPadding(5);
        table.addCell(c2);
    }

    private void addStyledCell(PdfPTable table, String text, Font font, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", font));
        cell.setBackgroundColor(bg);
        cell.setBorderColor(BORDER_GRAY);
        cell.setPadding(5);
        table.addCell(cell);
    }

    private void addSignatureCell(PdfPTable table, String label, Font font) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        Paragraph p = new Paragraph("_________________________\n" + label, font);
        p.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(p);
        table.addCell(cell);
    }
}
