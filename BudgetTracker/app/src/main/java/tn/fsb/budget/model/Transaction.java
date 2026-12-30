package tn.fsb.budget.model;

/**
 * JavaBean (POJO) représentant une opération : dépense ou revenu.
 */
public class Transaction {

    public static final int TYPE_EXPENSE = 0;
    public static final int TYPE_INCOME = 1;

    private long id;            // clé primaire (-1 si pas encore en base)
    private String title;
    private double amount;      // toujours positif
    private int type;           // TYPE_EXPENSE ou TYPE_INCOME
    private String category;
    private long date;          // millisecondes depuis 1970
    private String note;

    public Transaction(long id, String title, double amount, int type,
                       String category, long date, String note) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public boolean isIncome() { return type == TYPE_INCOME; }
}
