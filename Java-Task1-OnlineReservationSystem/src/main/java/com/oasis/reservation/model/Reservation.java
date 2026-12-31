package com.oasis.reservation.model;

public class Reservation {
    private final String pnr;
    private final String passengerName;
    private final int trainNumber;
    private final String trainName;
    private final String classType;
    private final String journeyDate;
    private final String sourceStation;
    private final String destinationStation;
    private final String bookedBy;
    private final String bookedAt;

    public Reservation(String pnr, String passengerName, int trainNumber, String trainName,
                       String classType, String journeyDate, String sourceStation,
                       String destinationStation, String bookedBy, String bookedAt) {
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.classType = classType;
        this.journeyDate = journeyDate;
        this.sourceStation = sourceStation;
        this.destinationStation = destinationStation;
        this.bookedBy = bookedBy;
        this.bookedAt = bookedAt;
    }

    public String getPnr() {
        return pnr;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public int getTrainNumber() {
        return trainNumber;
    }

    public String getTrainName() {
        return trainName;
    }

    public String getClassType() {
        return classType;
    }

    public String getJourneyDate() {
        return journeyDate;
    }

    public String getSourceStation() {
        return sourceStation;
    }

    public String getDestinationStation() {
        return destinationStation;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public String getBookedAt() {
        return bookedAt;
    }
}
