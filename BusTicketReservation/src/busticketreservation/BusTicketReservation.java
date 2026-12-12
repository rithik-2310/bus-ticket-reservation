/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */


package busticketreservation;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class BusTicketReservation extends JFrame {

    // Colours
    private static final Color BLUE = new Color(48, 91, 220);
    private static final Color DARK_BLUE = new Color(31, 54, 135);
    private static final Color TEAL = new Color(25, 160, 155);
    private static final Color BG = new Color(242, 246, 253);
    private static final Color TEXT = new Color(40, 50, 70);
    private static final Color MUTED = new Color(115, 125, 145);

    // Fare
    private static final double FARE_PER_KM = 2.0;

    // South Indian cities
    private final String[] cities = {
        "Bengaluru",
        "Mysuru",
        "Mangaluru",
        "Hubballi",
        "Belagavi",
        "Chennai",
        "Coimbatore",
        "Madurai",
        "Tiruchirappalli",
        "Kochi",
        "Thiruvananthapuram",
        "Hyderabad",
        "Vijayawada",
        "Visakhapatnam",
        "Tirupati"
    };

    // Coordinates: latitude and longitude
    private final double[][] coordinates = {
        {12.9716, 77.5946},
        {12.2958, 76.6394},
        {12.9141, 74.8560},
        {15.3647, 75.1240},
        {15.8497, 74.4977},
        {13.0827, 80.2707},
        {11.0168, 76.9558},
        {9.9252, 78.1198},
        {10.7905, 78.7047},
        {9.9312, 76.2673},
        {8.5241, 76.9366},
        {17.3850, 78.4867},
        {16.5062, 80.6480},
        {17.6868, 83.2185},
        {13.6288, 79.4192}
    };

    // GUI components
    private JComboBox<String> sourceBox;
    private JComboBox<String> destinationBox;
    private JSpinner passengerSpinner;

    private JLabel distanceLabel;
    private JLabel fareLabel;
    private JTextArea receiptArea;

    private JButton calculateButton;
    private JButton bookButton;
    private JButton downloadButton;
    private JButton resetButton;

    // Booking information
    private String bookingID;
    private String bookingDate;
    private String bookedSource;
    private String bookedDestination;

    private int bookedPassengers;
    private int bookedDistance;

    private double farePerPassenger;
    private double totalFare;

    private boolean fareCalculated = false;
    private boolean bookingConfirmed = false;

    public BusTicketReservation() {

        setTitle("VOYAGE | Premium Bus Reservation");
        setSize(1050, 750);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BG);

        createHeader();
        createMainContent();

        addEventListeners();

        setVisible(true);
    }

    // Header
    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BLUE);
        header.setBorder(new EmptyBorder(25, 35, 25, 35));

        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);

        JLabel brand = new JLabel("VOYAGE");
        brand.setFont(new Font("SansSerif", Font.BOLD, 30));
        brand.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("PREMIUM BUS RESERVATION");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(220, 230, 255));

        brandPanel.add(brand);
        brandPanel.add(Box.createVerticalStrut(5));
        brandPanel.add(subtitle);

        JLabel rightText = new JLabel("Travel comfortably. Travel confidently.");
        rightText.setFont(new Font("SansSerif", Font.PLAIN, 14));
        rightText.setForeground(Color.WHITE);

        header.add(brandPanel, BorderLayout.WEST);
        header.add(rightText, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // Main content
    private void createMainContent() {

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 22, 0));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Booking card
        JPanel bookingCard = createCard();
        bookingCard.setLayout(new BorderLayout(0, 18));

        JLabel bookingTitle = createTitle("Book Your Journey");
        bookingCard.add(bookingTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setOpaque(false);
        fieldsPanel.setLayout(new GridLayout(7, 1, 0, 9));

        sourceBox = new JComboBox<>(cities);
        destinationBox = new JComboBox<>(cities);

        sourceBox.setSelectedItem("Bengaluru");
        destinationBox.setSelectedItem("Chennai");

        passengerSpinner = new JSpinner(
            new SpinnerNumberModel(1, 1, 6, 1)
        );

        styleComboBox(sourceBox);
        styleComboBox(destinationBox);
        passengerSpinner.setFont(new Font("SansSerif", Font.PLAIN, 15));

        fieldsPanel.add(createField("Source City", sourceBox));
        fieldsPanel.add(createField("Destination City", destinationBox));
        fieldsPanel.add(createField("Number of Passengers", passengerSpinner));

        distanceLabel = new JLabel("Distance: Not calculated");
        distanceLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        distanceLabel.setForeground(DARK_BLUE);

        fareLabel = new JLabel("Total Fare: INR 0.00");
        fareLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        fareLabel.setForeground(BLUE);

        fieldsPanel.add(distanceLabel);
        fieldsPanel.add(fareLabel);

        calculateButton = createButton("Calculate Fare", BLUE, Color.WHITE);
        bookButton = createButton("Book Ticket", TEAL, Color.WHITE);

        fieldsPanel.add(calculateButton);
        fieldsPanel.add(bookButton);

        bookingCard.add(fieldsPanel, BorderLayout.CENTER);

        JLabel bookingNote = new JLabel(
            "<html><div style='width:320px;'>"
            + "Select your source, destination and passenger count. "
            + "Calculate the fare before confirming your booking."
            + "</div></html>"
        );
        bookingNote.setFont(new Font("SansSerif", Font.PLAIN, 12));
        bookingNote.setForeground(MUTED);

        bookingCard.add(bookingNote, BorderLayout.SOUTH);

        // Receipt card
        JPanel receiptCard = createCard();
        receiptCard.setLayout(new BorderLayout(0, 15));

        JLabel receiptTitle = createTitle("Your Booking Receipt");
        receiptCard.add(receiptTitle, BorderLayout.NORTH);

        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setLineWrap(true);
        receiptArea.setWrapStyleWord(true);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setForeground(TEXT);
        receiptArea.setBackground(new Color(248, 250, 255));
        receiptArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        receiptArea.setText(
            "WELCOME TO VOYAGE\n"
            + "----------------------------------\n\n"
            + "Your booking details will appear here.\n\n"
            + "1. Select your journey.\n"
            + "2. Calculate the fare.\n"
            + "3. Confirm your booking.\n"
            + "4. Download your ticket."
        );

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(
            new Color(225, 231, 242)
        ));

        receiptCard.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        bottomPanel.setOpaque(false);

        JLabel note = new JLabel("Thank you for choosing VOYAGE!");
        note.setFont(new Font("SansSerif", Font.ITALIC, 12));
        note.setForeground(MUTED);

        downloadButton = createButton(
            "Download Ticket (PDF)", BLUE, Color.WHITE
        );
        downloadButton.setEnabled(false);

        resetButton = createButton(
            "Reset Booking", new Color(235, 239, 248), DARK_BLUE
        );

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(downloadButton);
        buttonPanel.add(resetButton);

        bottomPanel.add(note);
        bottomPanel.add(buttonPanel);

        receiptCard.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(bookingCard);
        mainPanel.add(receiptCard);

        add(mainPanel, BorderLayout.CENTER);
    }

    // Card design
    private JPanel createCard() {

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(225, 231, 242)
            ),
            new EmptyBorder(22, 22, 22, 22)
        ));

        return panel;
    }

    private JLabel createTitle(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 21));
        label.setForeground(DARK_BLUE);

        return label;
    }

    private JPanel createField(String labelText, JComponent component) {

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT);

        component.setPreferredSize(new Dimension(200, 38));

        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private void styleComboBox(JComboBox<String> combo) {

        combo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT);
    }

    private JButton createButton(
        String text, Color background, Color foreground
    ) {

        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 12, 12, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Event listeners
    private void addEventListeners() {

        calculateButton.addActionListener(e -> calculateFare());

        bookButton.addActionListener(e -> bookTicket());

        downloadButton.addActionListener(e -> downloadTicket());

        resetButton.addActionListener(e -> resetForm());

        sourceBox.addActionListener(e -> invalidateFare());

        destinationBox.addActionListener(e -> invalidateFare());

        passengerSpinner.addChangeListener(e -> invalidateFare());
    }

    // Calculate distance using Haversine formula
    private int calculateDistance(int sourceIndex, int destinationIndex) {

        double lat1 = Math.toRadians(coordinates[sourceIndex][0]);
        double lon1 = Math.toRadians(coordinates[sourceIndex][1]);

        double lat2 = Math.toRadians(coordinates[destinationIndex][0]);
        double lon2 = Math.toRadians(coordinates[destinationIndex][1]);

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double earthRadius = 6371.0;

        // Approximate road distance
        double roadDistance = earthRadius * c * 1.25;

        return (int) Math.round(roadDistance);
    }

    // Calculate fare
    private void calculateFare() {

        int sourceIndex = sourceBox.getSelectedIndex();
        int destinationIndex = destinationBox.getSelectedIndex();

        if (sourceIndex == destinationIndex) {
            JOptionPane.showMessageDialog(
                this,
                "Source and destination cannot be the same.",
                "Invalid Journey",
                JOptionPane.WARNING_MESSAGE
            );
            invalidateFare();
            return;
        }

        int passengers = (Integer) passengerSpinner.getValue();

        int distance = calculateDistance(
            sourceIndex, destinationIndex
        );

        farePerPassenger = distance * FARE_PER_KM;
        totalFare = farePerPassenger * passengers;

        fareCalculated = true;
        bookingConfirmed = false;

        distanceLabel.setText("Distance: " + distance + " km");

        fareLabel.setText(
            String.format("Total Fare: INR %.2f", totalFare)
        );

        downloadButton.setEnabled(false);

        receiptArea.setText(
            "FARE DETAILS\n"
            + "----------------------------------\n\n"
            + "Source       : " + cities[sourceIndex] + "\n"
            + "Destination  : " + cities[destinationIndex] + "\n"
            + "Passengers   : " + passengers + "\n"
            + "Distance     : " + distance + " km\n\n"
            + "Fare per passenger : "
            + String.format("INR %.2f", farePerPassenger) + "\n"
            + "Total fare         : "
            + String.format("INR %.2f", totalFare) + "\n\n"
            + "----------------------------------\n"
            + "Please click Book Ticket to confirm."
        );
    }

    // Confirm booking
    private void bookTicket() {

        if (!fareCalculated) {
            JOptionPane.showMessageDialog(
                this,
                "Please calculate the fare first.",
                "Calculate Fare",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String source = (String) sourceBox.getSelectedItem();
        String destination = (String) destinationBox.getSelectedItem();

        int passengers = (Integer) passengerSpinner.getValue();

        int sourceIndex = sourceBox.getSelectedIndex();
        int destinationIndex = destinationBox.getSelectedIndex();

        int distance = calculateDistance(
            sourceIndex, destinationIndex
        );

        bookingID = "VYG-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();

        bookingDate = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a")
        );

        bookedSource = source;
        bookedDestination = destination;
        bookedPassengers = passengers;
        bookedDistance = distance;

        bookingConfirmed = true;

        downloadButton.setEnabled(true);

        receiptArea.setText(
            "             VOYAGE\n"
            + "       BOOKING CONFIRMED\n"
            + "----------------------------------\n\n"
            + "Booking ID   : " + bookingID + "\n"
            + "Booking Date : " + bookingDate + "\n\n"
            + "Source       : " + bookedSource + "\n"
            + "Destination  : " + bookedDestination + "\n"
            + "Passengers   : " + bookedPassengers + "\n"
            + "Distance     : " + bookedDistance + " km\n\n"
            + "Fare per person : "
            + String.format("INR %.2f", farePerPassenger) + "\n"
            + "Total Amount    : "
            + String.format("INR %.2f", totalFare) + "\n\n"
            + "----------------------------------\n"
            + "       HAVE A SAFE JOURNEY!\n"
            + "----------------------------------\n\n"
            + "Your ticket is ready to download."
        );

        JOptionPane.showMessageDialog(
            this,
            "Your ticket has been booked successfully!\n"
            + "Booking ID: " + bookingID,
            "Booking Confirmed",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Download ticket directly as PDF
    private void downloadTicket() {

        if (!bookingConfirmed) {
            JOptionPane.showMessageDialog(
                this,
                "Please confirm your booking first."
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Your VOYAGE Ticket");

        chooser.setSelectedFile(
            new File("VOYAGE_Ticket_" + bookingID + ".pdf")
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        String path = file.getAbsolutePath();

        if (!path.toLowerCase().endsWith(".pdf")) {
            file = new File(path + ".pdf");
        }

        if (file.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(
                this,
                "This file already exists. Do you want to replace it?",
                "Confirm Replace",
                JOptionPane.YES_NO_OPTION
            );

            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            byte[] pdf = createPDFTicket();

            try (FileOutputStream output = new FileOutputStream(file)) {
                output.write(pdf);
            }

            JOptionPane.showMessageDialog(
                this,
                "Your ticket has been downloaded successfully!\n\n"
                + "Saved at:\n" + file.getAbsolutePath(),
                "Download Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save the ticket.\n" + ex.getMessage(),
                "Download Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Create a simple PDF without external libraries
    private byte[] createPDFTicket() throws IOException {

        String[] lines = {
            "VOYAGE",
            "PREMIUM BUS RESERVATION",
            "----------------------------------------------",
            "              BOOKING CONFIRMED",
            "",
            "Booking ID       : " + bookingID,
            "Booking Date     : " + bookingDate,
            "",
            "SOURCE           : " + bookedSource,
            "DESTINATION      : " + bookedDestination,
            "PASSENGERS       : " + bookedPassengers,
            "DISTANCE         : " + bookedDistance + " km",
            "",
            "Fare per person  : INR "
                + String.format("%.2f", farePerPassenger),
            "TOTAL AMOUNT     : INR "
                + String.format("%.2f", totalFare),
            "",
            "----------------------------------------------",
            "Thank you for choosing VOYAGE.",
            "Have a safe and comfortable journey!",
            "",
            "This is a computer-generated booking ticket."
        };

        StringBuilder content = new StringBuilder();

        content.append("BT\n");

        int y = 780;

        for (int i = 0; i < lines.length; i++) {

            String line = makePDFSafe(lines[i]);

            int fontSize = (i == 0) ? 25 : 12;

            if (i == 0) {
                content.append("0.12 0.25 0.65 rg\n");
            } else {
                content.append("0 0 0 rg\n");
            }

            content.append("/F1 ")
                   .append(fontSize)
                   .append(" Tf\n");

            content.append("1 0 0 1 55 ")
                   .append(y)
                   .append(" Tm\n");

            content.append("(")
                   .append(escapePDFText(line))
                   .append(") Tj\n");

            y -= (i == 0) ? 38 : 25;
        }

        content.append("ET\n");

        byte[] contentBytes = content.toString().getBytes(
            StandardCharsets.US_ASCII
        );

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();

        writePDF(pdf, "%PDF-1.4\n");

        int[] offsets = new int[6];

        offsets[1] = pdf.size();
        writePDF(pdf,
            "1 0 obj\n"
            + "<< /Type /Catalog /Pages 2 0 R >>\n"
            + "endobj\n"
        );

        offsets[2] = pdf.size();
        writePDF(pdf,
            "2 0 obj\n"
            + "<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n"
            + "endobj\n"
        );

        offsets[3] = pdf.size();
        writePDF(pdf,
            "3 0 obj\n"
            + "<< /Type /Page /Parent 2 0 R "
            + "/MediaBox [0 0 595 842] "
            + "/Resources << /Font << /F1 4 0 R >> >> "
            + "/Contents 5 0 R >>\n"
            + "endobj\n"
        );

        offsets[4] = pdf.size();
        writePDF(pdf,
            "4 0 obj\n"
            + "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\n"
            + "endobj\n"
        );

        offsets[5] = pdf.size();

        writePDF(pdf,
            "5 0 obj\n"
            + "<< /Length " + contentBytes.length + " >>\n"
            + "stream\n"
        );

        pdf.write(contentBytes);

        writePDF(pdf, "endstream\nendobj\n");

        int xrefPosition = pdf.size();

        writePDF(pdf, "xref\n0 6\n");
        writePDF(pdf, "0000000000 65535 f \n");

        for (int i = 1; i <= 5; i++) {

            writePDF(
                pdf,
                String.format("%010d 00000 n \n", offsets[i])
            );
        }

        writePDF(pdf,
            "trailer\n"
            + "<< /Size 6 /Root 1 0 R >>\n"
            + "startxref\n"
            + xrefPosition
            + "\n%%EOF"
        );

        return pdf.toByteArray();
    }

    // Write ASCII text into the PDF
    private void writePDF(ByteArrayOutputStream output, String text)
            throws IOException {

        output.write(text.getBytes(StandardCharsets.US_ASCII));
    }

    // Escape special PDF characters
    private String escapePDFText(String text) {

        return text.replace("\\", "\\\\")
                   .replace("(", "\\(")
                   .replace(")", "\\)");
    }

    // Keep PDF text compatible with standard Helvetica
    private String makePDFSafe(String text) {

        return text.replaceAll("[^\\x20-\\x7E]", "?");
    }

    // Disable old booking when journey details change
    private void invalidateFare() {

        fareCalculated = false;
        bookingConfirmed = false;

        if (distanceLabel != null) {
            distanceLabel.setText("Distance: Not calculated");
        }

        if (fareLabel != null) {
            fareLabel.setText("Total Fare: INR 0.00");
        }

        if (downloadButton != null) {
            downloadButton.setEnabled(false);
        }
    }

    // Reset form
    private void resetForm() {

        sourceBox.setSelectedItem("Bengaluru");
        destinationBox.setSelectedItem("Chennai");

        passengerSpinner.setValue(1);

        fareCalculated = false;
        bookingConfirmed = false;

        distanceLabel.setText("Distance: Not calculated");
        fareLabel.setText("Total Fare: INR 0.00");

        receiptArea.setText(
            "WELCOME TO VOYAGE\n"
            + "----------------------------------\n\n"
            + "Your booking details will appear here.\n\n"
            + "1. Select your journey.\n"
            + "2. Calculate the fare.\n"
            + "3. Confirm your booking.\n"
            + "4. Download your ticket."
        );

        downloadButton.setEnabled(false);
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new BusTicketReservation();
        });
    }
}
