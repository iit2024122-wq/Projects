package com.busbooking.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Booking implements Serializable {
    private Long id;
    private User user;
    private Bus bus;
    private LocalDateTime bookingTime;
    private int seatNumber;
    private BigDecimal totalFare;
    private String status;
    private String paymentId;
    private String comments;

    public Booking() {
    }

    public Booking(Long id, User user, Bus bus, LocalDateTime bookingTime,
                   int seatNumber, BigDecimal totalFare, String status,
                   String paymentId, String comments) {
        this.id = id;
        this.user = user;
        this.bus = bus;
        this.bookingTime = bookingTime;
        this.seatNumber = seatNumber;
        this.totalFare = totalFare;
        this.status = status;
        this.paymentId = paymentId;
        this.comments = comments;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Bus getBus() {
        return bus;
    }

    public void setBus(Bus bus) {
        this.bus = bus;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public BigDecimal getTotalFare() {
        return totalFare;
    }

    public void setTotalFare(BigDecimal totalFare) {
        this.totalFare = totalFare;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    public Long getBusId() {
        return bus != null ? bus.getId() : null;
    }

    @Override
    public String toString() {
        return "Booking{" +
            "id=" + id +
            ", user=" + user +
            ", bus=" + bus +
            ", bookingTime=" + bookingTime +
            ", seatNumber=" + seatNumber +
            ", totalFare=" + totalFare +
            ", status='" + status + '\'' +
            ", paymentId='" + paymentId + '\'' +
            ", comments='" + comments + '\'' +
            '}';
    }
}