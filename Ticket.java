import java.util.Locale;

public class Ticket {
 public static final String WAITING = "waiting";
 public static final String IN_PROGRESS = "in progress";
 public static final String READY = "Ready to pick up";
 
 public static final String[] SERVICE_TYPES = {"Regular servicing", "Mechanical repair", "Diagnosis", "Parts replacement", "Other"};
 
 private final int id, serviceType;
 private final String plate, customerName, phone, address, details, createdBy, createdOn;
 private String status , partsSummary = "-";
 private double labourHours, labourCost, partsCost, total;
 public Ticket(int id, String plate, String customerName, String phone, String address, int serviceType, String details, String status, String createdBy, String createdOn) {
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
 public int getServiceType() { return serviceType; }
 public String getServiceLabel() { return SERVICE_TYPES[serviceType]; }
 public String getPlate() { return plate; }
 public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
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
    public boolean isActive() { return !status.equals(READY); }

    public void complete(double hours, double labour, double parts, String summary) {
        status = READY;
        labourHours = hours;
        labourCost = labour;
        partsCost = parts;
        partsSummary = summary;
        total = Math.round((labour + parts) * 100.0) / 100.0;
    }
public String toLine() {
    return id + "|" + plate + "|" + customerName + "|" + phone + "|" + address + "|" + serviceType + "|" + details + "|" + status + "|" + createdBy + "|" + createdOn + "|" + String.format(Locale.US, "%.2f|%.2f|%.2f", labourHours, labourCost, partsCost) + "|" + partsSummary + "|" + String.format(Locale.US, "%.2f", total);
}
public static Ticket fromLine(String line) {
    String[] f = line.split("\\|", -1);
    int type = Integer.parseInt(f[5]);
    int id = Integer.parseInt(f[0]);
    Ticket t = new Ticket(id, f[1], f[2], f[3], f[4], type, f[6], f[7], f[8], f[9]);
    t.labourHours = Double.parseDouble(f[10]);
    t.labourCost = Double.parseDouble(f[11]);
    t.partsCost = Double.parseDouble(f[12]);
    t.partsSummary = f[13];
    t.total = Double.parseDouble(f[14]);
    return t;
}
}
