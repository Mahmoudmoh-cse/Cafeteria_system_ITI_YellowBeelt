package Core;

public class Student {
    private int id;
    private String studentCode;
    private String name;
    private String email;
    private LoyaltyAccount account;

    public Student() {
        this.account = new LoyaltyAccount();
    }

    public Student(String name, String studentCode, String email) {
        this.name = name;
        this.studentCode = studentCode;
        this.email = email; // تعيين الإيميل
        this.account = new LoyaltyAccount();
    }

    public Student(int id, String name, String studentCode, String email, LoyaltyAccount account) {
        this.id = id;
        this.name = name;
        this.studentCode = studentCode;
        this.email = email;
        this.account = account;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; } // ✅ getter
    public void setEmail(String email) { this.email = email; } // ✅ setter

    public LoyaltyAccount getAccount() { return account; }
    public void setAccount(LoyaltyAccount account) { this.account = account; }

    // Legacy getter
    public LoyaltyAccount getLoyaltyAccount() { return account; }
    public void setLoyaltyAccount(LoyaltyAccount account) { this.account = account; }
}
