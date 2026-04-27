package com.bookmytrip.booking.controller;

import com.bookmytrip.booking.model.Booking;
import com.bookmytrip.booking.repository.BookingRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Controller
public class TicketController {

    private final BookingRepository bookingRepository;

    public TicketController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/user/ticket/pdf/{id}")
    public void downloadTicketPdf(@PathVariable Long id, HttpServletResponse response) throws IOException {

        Booking booking = bookingRepository.findById(id).orElse(null);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=ticket_" + id + ".pdf");

        Document document = new Document();

        try {
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            document.add(new Paragraph("BookMyTrip Ticket"));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Booking ID: " + booking.getId()));
            document.add(new Paragraph("Passenger Name: " + booking.getPassengerName()));
            document.add(new Paragraph("Seat: " + booking.getSeatNumber()));
            document.add(new Paragraph("Amount: ₹ " + booking.getAmount()));

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Thank you for booking!"));

        } catch (Exception e) {
            throw new IOException("PDF error", e);
        } finally {
            document.close();
        }
    }
}