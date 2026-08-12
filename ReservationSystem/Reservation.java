public class Reservation {

    private final String pnr;
    private final String passengerName;
    private final String trainNo;
    private final String trainName;
    private final String classType;
    private final String dateOfJourney;
    private final String source;
    private final String destination;

    public Reservation(String pnr, String passengerName, String trainNo, String trainName,
                       String classType, String dateOfJourney, String source, String destination) {
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.trainNo = trainNo;
        this.trainName = trainName;
        this.classType = classType;
        this.dateOfJourney = dateOfJourney;
        this.source = source;
        this.destination = destination;
    }

    public String getPnr() {
        return pnr;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getTrainNo() {
        return trainNo;
    }

    public String getTrainName() {
        return trainName;
    }

    public String getClassType() {
        return classType;
    }

    public String getDateOfJourney() {
        return dateOfJourney;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public String toMultilineString() {
        return "PNR: " + pnr
                + "\nPassenger: " + passengerName
                + "\nTrain: " + trainNo + " - " + trainName
                + "\nClass: " + classType
                + "\nDate of Journey: " + dateOfJourney
                + "\nRoute: " + source + " -> " + destination;
    }
}