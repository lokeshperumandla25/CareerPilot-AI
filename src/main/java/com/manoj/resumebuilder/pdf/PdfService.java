package com.manoj.resumebuilder.pdf;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Service
public class PdfService {

    private static final Font TITLE_FONT =
            new Font(Font.HELVETICA, 20, Font.BOLD);

    private static final Font SECTION_FONT =
            new Font(Font.HELVETICA, 12, Font.BOLD);

    private static final Font SUBSECTION_FONT =
            new Font(Font.HELVETICA, 10, Font.BOLD);

    private static final Font BODY_FONT =
            new Font(Font.HELVETICA, 9, Font.NORMAL);

    private static final Font BULLET_FONT =
            new Font(Font.HELVETICA, 9, Font.NORMAL);

    public byte[] generateResumePdf(String resume)
            throws DocumentException {

        if (resume == null || resume.isBlank()) {
            throw new IllegalArgumentException(
                    "Resume content cannot be empty."
            );
        }

        ByteArrayOutputStream out =
                new ByteArrayOutputStream();

        Document document = new Document(
                PageSize.A4,
                40,
                40,
                35,
                35
        );

        PdfWriter.getInstance(document, out);

        document.open();

        String[] lines = resume.split("\\R");

        boolean firstHeading = true;

        for (String rawLine : lines) {

            String line = rawLine.trim();

            if (line.isEmpty()) {
                continue;
            }

            /*
             * Main resume title
             * Example:
             * # MANOJ PANDA
             */
            if (line.startsWith("# ")
                    && !line.startsWith("## ")) {

                String title = line.substring(2).trim();

                Paragraph paragraph =
                        new Paragraph(title, TITLE_FONT);

                paragraph.setAlignment(Element.ALIGN_CENTER);
                paragraph.setSpacingAfter(8);

                document.add(paragraph);

                firstHeading = false;

                continue;
            }

            /*
             * Section headings
             * Example:
             * ## EXPERIENCE
             * ## SKILLS
             * ## EDUCATION
             */
            if (line.startsWith("## ")
                    && !line.startsWith("### ")) {

                String section =
                        line.substring(3).trim();

                Paragraph paragraph =
                        new Paragraph(section.toUpperCase(),
                                SECTION_FONT);

                paragraph.setSpacingBefore(
                        firstHeading ? 4 : 10
                );

                paragraph.setSpacingAfter(5);

                document.add(paragraph);

                firstHeading = false;

                continue;
            }

            /*
             * Subsections
             * Example:
             * ### Software Engineer — ABC Company
             */
            if (line.startsWith("### ")) {

                String subsection =
                        line.substring(4).trim();

                Paragraph paragraph =
                        new Paragraph(
                                subsection,
                                SUBSECTION_FONT
                        );

                paragraph.setSpacingBefore(5);
                paragraph.setSpacingAfter(3);

                document.add(paragraph);

                continue;
            }

            /*
             * Markdown bullet
             */
            if (line.startsWith("- ")
                    || line.startsWith("* ")) {

                String bullet =
                        line.substring(2).trim();

                Paragraph paragraph =
                        new Paragraph(
                                "• " + bullet,
                                BULLET_FONT
                        );

                paragraph.setIndentationLeft(12);
                paragraph.setFirstLineIndent(-8);
                paragraph.setSpacingAfter(2);

                document.add(paragraph);

                continue;
            }

            /*
             * Markdown bold markers
             */
            String cleanedLine =
                    line.replace("**", "");

            /*
             * Normal resume text
             */
            Paragraph paragraph =
                    new Paragraph(
                            cleanedLine,
                            BODY_FONT
                    );

            paragraph.setSpacingAfter(4);

            document.add(paragraph);
        }

        document.close();

        return out.toByteArray();
    }
}