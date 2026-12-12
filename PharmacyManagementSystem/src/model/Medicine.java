package model;

public class Medicine {
    private int medicineId;
    private String name;
    private String genericName;
    private String dosageForm;
    private String strength;
    private double unitPrice;
    private int reorderLevel;
    private int currentStock;

    // Constructor
    public Medicine(int medicineId, String name, String genericName,
                    String dosageForm, String strength,
                    double unitPrice, int reorderLevel, int currentStock) {
        this.medicineId   = medicineId;
        this.name         = name;
        this.genericName  = genericName;
        this.dosageForm   = dosageForm;
        this.strength     = strength;
        this.unitPrice    = unitPrice;
        this.reorderLevel = reorderLevel;
        this.currentStock = currentStock;
    }

    // Getters
    public int    getMedicineId()   { return medicineId; }
    public String getName()         { return name; }
    public String getGenericName()  { return genericName; }
    public String getDosageForm()   { return dosageForm; }
    public String getStrength()     { return strength; }
    public double getUnitPrice()    { return unitPrice; }
    public int    getReorderLevel() { return reorderLevel; }
    public int    getCurrentStock() { return currentStock; }

    // Setters
    public void setName(String name)               { this.name = name; }
    public void setUnitPrice(double unitPrice)     { this.unitPrice = unitPrice; }
    public void setCurrentStock(int currentStock)  { this.currentStock = currentStock; }
}