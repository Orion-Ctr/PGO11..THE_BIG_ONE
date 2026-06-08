public abstract class Equipment implements Displayable {

    private String id;
    private String name;
    private double baseDailyPrice;
    private boolean available;

    public Equipment(String id, String name, double baseDailyPrice) {
        this.id = id;
        this.name = name;
        this.baseDailyPrice = baseDailyPrice;
        this.available = true;
    }

    public String getId()              { return id; }
    public String getName()            { return name; }
    public double getBaseDailyPrice()  { return baseDailyPrice; }
    public boolean isAvailable()       { return available; }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Each subclass calculates its own daily price
    public abstract double calculateDailyPrice();

    // Each subclass returns a short description of its specific fields
    public abstract String getDetails();

    @Override
    public String getDisplayText() {
        String status = available ? "Available" : "Not available";
        return "Equipment[" + id + "] " + name + " | " + getDetails() +
                " | Daily price: " + calculateDailyPrice() + " PLN | " + status;
    }
}
