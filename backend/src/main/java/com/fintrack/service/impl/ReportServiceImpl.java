package com.fintrack.service.impl;

import com.fintrack.entity.*;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.ReportService;
import com.fintrack.specification.TransactionSpecification;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.opencsv.CSVWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter SHORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;

    public ReportServiceImpl(TransactionRepository transactionRepository,
                             AccountRepository accountRepository,
                             UserRepository userRepository,
                             BudgetRepository budgetRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.budgetRepository = budgetRepository;
    }

    @Override
    public byte[] exportTransactionsToCsv(UUID userId, Instant startDate, Instant endDate, UUID accountId) {
        log.info("Generating transactions CSV export for user {}", userId);

        Specification<Transaction> spec = TransactionSpecification.withFilters(
                userId, null, null, accountId, startDate, endDate, null, null, null
        );

        List<Transaction> transactions = transactionRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "transactionDate"));

        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            // CSV Header
            writer.writeNext(new String[]{
                    "Transaction ID",
                    "Date (UTC)",
                    "Account",
                    "Type",
                    "Category",
                    "Amount",
                    "Currency",
                    "Payment Method",
                    "Description",
                    "Notes"
            });

            for (Transaction t : transactions) {
                String accountName = t.getAccount() != null ? t.getAccount().getName() : "";
                String categoryName = t.getCategory() != null ? t.getCategory().getName() : "";
                String currency = t.getAccount() != null ? t.getAccount().getCurrency() : "USD";
                String formattedDate = t.getTransactionDate() != null ? DATE_FORMATTER.format(t.getTransactionDate()) : "";

                writer.writeNext(new String[]{
                        t.getId() != null ? t.getId().toString() : "",
                        formattedDate,
                        accountName,
                        t.getType() != null ? t.getType().name() : "",
                        categoryName,
                        t.getAmount() != null ? t.getAmount().setScale(2, RoundingMode.HALF_UP).toString() : "0.00",
                        currency,
                        t.getPaymentMethod() != null ? t.getPaymentMethod().name() : "",
                        t.getDescription() != null ? t.getDescription() : "",
                        t.getNotes() != null ? t.getNotes() : ""
                });
            }
        } catch (IOException e) {
            log.error("Failed to generate transactions CSV for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Error generating transactions CSV export", e);
        }

        return sw.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] exportStatementToPdf(UUID userId, UUID accountId, Instant startDate, Instant endDate) {
        log.info("Generating PDF account statement for user {} and account {}", userId, accountId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        Specification<Transaction> spec = TransactionSpecification.withFilters(
                userId, null, null, accountId, startDate, endDate, null, null, null
        );
        List<Transaction> transactions = transactionRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "transactionDate"));

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            if (t.getType() == TransactionType.INCOME) {
                totalIncome = totalIncome.add(t.getAmount());
            } else if (t.getType() == TransactionType.EXPENSE) {
                totalExpense = totalExpense.add(t.getAmount());
            } else if (t.getType() == TransactionType.TRANSFER) {
                if (t.getAccount() != null && t.getAccount().getId().equals(accountId)) {
                    totalExpense = totalExpense.add(t.getAmount()); // Outgoing transfer
                } else if (t.getTargetAccount() != null && t.getTargetAccount().getId().equals(accountId)) {
                    totalIncome = totalIncome.add(t.getAmount()); // Incoming transfer
                }
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Colors & Fonts
            Color primaryColor = new Color(15, 23, 42); // Slate 900
            Color headerBg = new Color(30, 41, 59);     // Slate 800
            Color accentColor = new Color(99, 102, 241); // Indigo 500
            Color lightGray = new Color(248, 250, 252); // Slate 50

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, primaryColor);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font incomeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(22, 163, 74));
            Font expenseFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(220, 38, 38));

            // Document Header
            Paragraph title = new Paragraph("FinTrack Account Statement", titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            document.add(title);

            Paragraph subtitle = new Paragraph("Generated on " + DATE_FORMATTER.format(Instant.now()) + " UTC", subTitleFont);
            subtitle.setSpacingAfter(15f);
            document.add(subtitle);

            // Account & User Info Table
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingAfter(15f);

            addInfoCell(infoTable, "Account Holder", user.getFullName(), boldFont, regularFont);
            addInfoCell(infoTable, "Account Name", account.getName() + " (" + account.getAccountType().name() + ")", boldFont, regularFont);
            addInfoCell(infoTable, "Email Address", user.getEmail(), boldFont, regularFont);
            addInfoCell(infoTable, "Current Balance", account.getCurrency() + " " + account.getCurrentBalance().setScale(2, RoundingMode.HALF_UP), boldFont, regularFont);
            String period = (startDate != null ? SHORT_DATE_FORMATTER.format(startDate) : "All Time") +
                    " to " + (endDate != null ? SHORT_DATE_FORMATTER.format(endDate) : "Present");
            addInfoCell(infoTable, "Statement Period", period, boldFont, regularFont);
            addInfoCell(infoTable, "Net Inflow/Outflow", account.getCurrency() + " " + totalIncome.subtract(totalExpense).setScale(2, RoundingMode.HALF_UP), boldFont, regularFont);
            document.add(infoTable);

            // Summary Metric Boxes
            PdfPTable summaryTable = new PdfPTable(3);
            summaryTable.setWidthPercentage(100);
            summaryTable.setSpacingAfter(20f);

            addMetricBox(summaryTable, "Total Deposits / Inflow", account.getCurrency() + " " + totalIncome.setScale(2, RoundingMode.HALF_UP), new Color(240, 253, 244), new Color(22, 163, 74));
            addMetricBox(summaryTable, "Total Outflow / Expenses", account.getCurrency() + " " + totalExpense.setScale(2, RoundingMode.HALF_UP), new Color(254, 242, 242), new Color(220, 38, 38));
            addMetricBox(summaryTable, "Current Account Balance", account.getCurrency() + " " + account.getCurrentBalance().setScale(2, RoundingMode.HALF_UP), lightGray, primaryColor);
            document.add(summaryTable);

            // Transactions Table
            Paragraph txHeader = new Paragraph("Statement Transactions (" + transactions.size() + " records)", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primaryColor));
            txHeader.setSpacingAfter(8f);
            document.add(txHeader);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2.5f, 4.5f, 2.5f, 2.0f, 2.5f});

            addHeaderCell(table, "Date", headerBg, headerFont);
            addHeaderCell(table, "Description", headerBg, headerFont);
            addHeaderCell(table, "Category", headerBg, headerFont);
            addHeaderCell(table, "Type", headerBg, headerFont);
            addHeaderCell(table, "Amount", headerBg, headerFont);

            for (int i = 0; i < transactions.size(); i++) {
                Transaction t = transactions.get(i);
                Color rowBg = (i % 2 == 0) ? Color.WHITE : lightGray;

                String dateStr = t.getTransactionDate() != null ? SHORT_DATE_FORMATTER.format(t.getTransactionDate()) : "";
                String desc = t.getDescription() != null ? t.getDescription() : "";
                String cat = t.getCategory() != null ? t.getCategory().getName() : "-";
                String typeStr = t.getType() != null ? t.getType().name() : "";

                boolean isPositive = t.getType() == TransactionType.INCOME ||
                        (t.getType() == TransactionType.TRANSFER && t.getTargetAccount() != null && t.getTargetAccount().getId().equals(accountId));

                String prefix = isPositive ? "+" : "-";
                String amtStr = prefix + account.getCurrency() + " " + t.getAmount().setScale(2, RoundingMode.HALF_UP);
                Font amtFont = isPositive ? incomeFont : expenseFont;

                addRowCell(table, dateStr, rowBg, regularFont, Element.ALIGN_LEFT);
                addRowCell(table, desc, rowBg, regularFont, Element.ALIGN_LEFT);
                addRowCell(table, cat, rowBg, regularFont, Element.ALIGN_LEFT);
                addRowCell(table, typeStr, rowBg, regularFont, Element.ALIGN_CENTER);
                addRowCell(table, amtStr, rowBg, amtFont, Element.ALIGN_RIGHT);
            }

            if (transactions.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("No transactions found for the specified period.", regularFont));
                emptyCell.setColspan(5);
                emptyCell.setPadding(12f);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(emptyCell);
            }

            document.add(table);

            // Footer Note
            Paragraph footer = new Paragraph("This is a computer-generated bank statement from FinTrack Personal Finance Management Platform.", subTitleFont);
            footer.setSpacingBefore(20f);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

        } catch (DocumentException e) {
            log.error("Error generating PDF statement for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Error rendering PDF statement", e);
        } finally {
            document.close();
        }

        return out.toByteArray();
    }

    @Override
    public byte[] exportMonthlyReportToPdf(UUID userId, int month, int year) {
        log.info("Generating PDF monthly report for user {} for {}/{}", userId, month, year);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        YearMonth ym = YearMonth.of(year, month);
        Instant start = ym.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = ym.atEndOfMonth().atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();

        Specification<Transaction> spec = TransactionSpecification.withFilters(
                userId, null, null, null, start, end, null, null, null
        );
        List<Transaction> transactions = transactionRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "transactionDate"));

        BigDecimal totalIncome = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.INCOME, start, end);
        BigDecimal totalExpense = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.EXPENSE, start, end);
        BigDecimal netSavings = totalIncome.subtract(totalExpense);

        List<Budget> budgets = budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(userId, month, year);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Color primaryColor = new Color(15, 23, 42);
            Color headerBg = new Color(30, 41, 59);
            Color lightGray = new Color(248, 250, 252);

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, primaryColor);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font incomeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(22, 163, 74));
            Font expenseFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(220, 38, 38));

            Paragraph title = new Paragraph("FinTrack Monthly Financial Report", titleFont);
            document.add(title);

            Paragraph subtitle = new Paragraph("Period: " + ym.format(DateTimeFormatter.ofPattern("MMMM yyyy")) + " | User: " + user.getFullName(), subTitleFont);
            subtitle.setSpacingAfter(15f);
            document.add(subtitle);

            // 3-Box Cash Flow Summary
            PdfPTable summaryTable = new PdfPTable(3);
            summaryTable.setWidthPercentage(100);
            summaryTable.setSpacingAfter(15f);

            addMetricBox(summaryTable, "Total Income", "USD " + totalIncome.setScale(2, RoundingMode.HALF_UP), new Color(240, 253, 244), new Color(22, 163, 74));
            addMetricBox(summaryTable, "Total Expenses", "USD " + totalExpense.setScale(2, RoundingMode.HALF_UP), new Color(254, 242, 242), new Color(220, 38, 38));
            Color savingsColor = netSavings.compareTo(BigDecimal.ZERO) >= 0 ? new Color(22, 163, 74) : new Color(220, 38, 38);
            addMetricBox(summaryTable, "Net Monthly Savings", "USD " + netSavings.setScale(2, RoundingMode.HALF_UP), lightGray, savingsColor);
            document.add(summaryTable);

            // Budget Adherence Section if budgets exist
            if (!budgets.isEmpty()) {
                Paragraph budgetHeading = new Paragraph("Budget Performance", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primaryColor));
                budgetHeading.setSpacingAfter(6f);
                document.add(budgetHeading);

                PdfPTable bTable = new PdfPTable(4);
                bTable.setWidthPercentage(100);
                bTable.setWidths(new float[]{4.0f, 2.5f, 2.5f, 2.5f});
                bTable.setSpacingAfter(15f);

                addHeaderCell(bTable, "Category", headerBg, headerFont);
                addHeaderCell(bTable, "Budgeted", headerBg, headerFont);
                addHeaderCell(bTable, "Spent", headerBg, headerFont);
                addHeaderCell(bTable, "Status", headerBg, headerFont);

                for (Budget b : budgets) {
                    BigDecimal spent = transactionRepository.sumExpensesByCategoryAndDateRange(userId, b.getCategory().getId(), start, end);
                    boolean exceeded = spent.compareTo(b.getAmount()) > 0;
                    String statusStr = exceeded ? "EXCEEDED" : "ON TRACK";
                    Font statusFont = exceeded ? expenseFont : incomeFont;

                    addRowCell(bTable, b.getCategory().getName(), Color.WHITE, regularFont, Element.ALIGN_LEFT);
                    addRowCell(bTable, "USD " + b.getAmount().setScale(2, RoundingMode.HALF_UP), Color.WHITE, regularFont, Element.ALIGN_RIGHT);
                    addRowCell(bTable, "USD " + spent.setScale(2, RoundingMode.HALF_UP), Color.WHITE, regularFont, Element.ALIGN_RIGHT);
                    addRowCell(bTable, statusStr, Color.WHITE, statusFont, Element.ALIGN_CENTER);
                }
                document.add(bTable);
            }

            // Recent Transactions Breakdown
            Paragraph txHeading = new Paragraph("Monthly Transactions Log (" + transactions.size() + " items)", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primaryColor));
            txHeading.setSpacingAfter(6f);
            document.add(txHeading);

            PdfPTable tTable = new PdfPTable(5);
            tTable.setWidthPercentage(100);
            tTable.setWidths(new float[]{2.5f, 4.5f, 2.5f, 2.0f, 2.5f});

            addHeaderCell(tTable, "Date", headerBg, headerFont);
            addHeaderCell(tTable, "Description", headerBg, headerFont);
            addHeaderCell(tTable, "Category", headerBg, headerFont);
            addHeaderCell(tTable, "Type", headerBg, headerFont);
            addHeaderCell(tTable, "Amount", headerBg, headerFont);

            for (int i = 0; i < transactions.size(); i++) {
                Transaction t = transactions.get(i);
                Color rowBg = (i % 2 == 0) ? Color.WHITE : lightGray;
                String sign = t.getType() == TransactionType.INCOME ? "+" : "-";
                Font amtF = t.getType() == TransactionType.INCOME ? incomeFont : expenseFont;

                addRowCell(tTable, SHORT_DATE_FORMATTER.format(t.getTransactionDate()), rowBg, regularFont, Element.ALIGN_LEFT);
                addRowCell(tTable, t.getDescription(), rowBg, regularFont, Element.ALIGN_LEFT);
                addRowCell(tTable, t.getCategory() != null ? t.getCategory().getName() : "-", rowBg, regularFont, Element.ALIGN_LEFT);
                addRowCell(tTable, t.getType().name(), rowBg, regularFont, Element.ALIGN_CENTER);
                addRowCell(tTable, sign + "USD " + t.getAmount().setScale(2, RoundingMode.HALF_UP), rowBg, amtF, Element.ALIGN_RIGHT);
            }

            if (transactions.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("No transactions logged in this month.", regularFont));
                emptyCell.setColspan(5);
                emptyCell.setPadding(10f);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                tTable.addCell(emptyCell);
            }

            document.add(tTable);

            Paragraph footer = new Paragraph("FinTrack — Financial Intelligence & Wealth Tracking Platform", subTitleFont);
            footer.setSpacingBefore(15f);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

        } catch (DocumentException e) {
            log.error("Error generating monthly PDF report for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Error rendering monthly PDF report", e);
        } finally {
            document.close();
        }

        return out.toByteArray();
    }

    private void addInfoCell(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(3f);
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + ": ", labelFont));
        p.add(new Chunk(value != null ? value : "-", valueFont));
        cell.addElement(p);
        table.addCell(cell);
    }

    private void addMetricBox(PdfPTable table, String label, String value, Color bgColor, Color textColor) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(bgColor);
        cell.setBorderColor(new Color(226, 232, 240));
        cell.setBorderWidth(1f);
        cell.setPadding(10f);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);

        Paragraph pLabel = new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
        pLabel.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(pLabel);

        Paragraph pValue = new Paragraph(value, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, textColor));
        pValue.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(pValue);

        table.addCell(cell);
    }

    private void addHeaderCell(PdfPTable table, String title, Color bg, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(title, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(6f);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addRowCell(PdfPTable table, String content, Color bg, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(content, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(5f);
        cell.setHorizontalAlignment(alignment);
        cell.setBorderColor(new Color(241, 245, 249));
        table.addCell(cell);
    }
}
