import java.util.Locale;

public class Ticket {
    public static final String WAITING = "Waiting";
    public static final String IN_PROGRESS = "In progress";
    public static final String READY = "Ready to pick up";

    public static final String[] SERVICE_TYPES = {
        "Regular servicing", "Mechanical repair", "Diagnosis", "Parts replacement", "Other"
    };

    private final int id;
    private final String plate;
    private final String customerName;
    private final String phone;
    private final String address;
    private final int serviceType;
    private final String details;
    private String status;
    private final String createdBy;
    private final String createdOn;
    private double labourHours;
    private double labourCost;
    private double partsCost;
    private String partsSummary = "-";
    private double total;

    public Ticket(int id, String plate, String customerName, String phone, String address,
                  int serviceType, String details, String status, String createdBy, String createdOn) {
        this.id = id;
        this.plate = plate;
        this.customerName = customerName;
        this.phone = phone;
        this.address = address;
        this.serviceType = serviceType;
        this.details = details;
        this.status = status;
        this.createdBy = createdBy;
        this.createdOn = createdOn;
    }

    public int getId() { return id; }
    public String getPlate() { return plate; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public int getServiceType() { return serviceType; }
    public String getServiceLabel() { return SERVICE_TYPES[serviceType]; }
    public String getDetails() { return details; }
    public String getStatus() { return status; }
    public String getCreatedBy() { return createdBy; }
    public String getCreatedOn() { return createdOn; }
    public double getLabourHours() { return labourHours; }
    public double getLabourCost() { return labourCost; }
    public double getPartsCost() { return partsCost; }
    public String getPartsSummary() { return partsSummary; }
    public double getTotal() { return total; }

    public void setStatus(String status) { this.status = status; }

    public boolean isActive() {
        return !status.equals(READY);
    }

    public void complete(double hours, double labourCost, double partsCost, String partsSummary) {
        this.status = READY;
        this.labourHours = hours;
        this.labourCost = labourCost;
        this.partsCost = partsCost;
        this.partsSummary = partsSummary.isEmpty() ? "-" : partsSummary;
        this.total = Ui.round2(labourCost + partsCost);
    }

    public String toLine() {
        return String.format(Locale.US, "%d|%s|%s|%s|%s|%d|%s|%s|%s|%s|%.2f|%.2f|%.2f|%s|%.2f", id, plate,
                customerName, phone, address, serviceType, details, status, createdBy, createdOn,
                labourHours, labourCost, partsCost, partsSummary, total);
    }

    public static Ticket fromLine(String line) {
        String[] f = line.split("\\|", -1);
        if (f.length != 15) throw new IllegalArgumentException("damaged ticket record");
        int type = Integer.parseInt(f[5]);
        if (type < 0 || type >= SERVICE_TYPES.length) throw new IllegalArgumentException("unknown service type");
        Ticket t = new Ticket(Integer.parseInt(f[0]), f[1], f[2], f[3], f[4], type, f[6], f[7], f[8], f[9]);
        t.labourHours = Double.parseDouble(f[10]);
        t.labourCost = Double.parseDouble(f[11]);
        t.partsCost = Double.parseDouble(f[12]);
        t.partsSummary = f[13];
        t.total = Double.parseDouble(f[14]);
        return t;
    }
}
