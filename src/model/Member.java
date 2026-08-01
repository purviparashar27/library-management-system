package model;

public class Member {
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private String joinDate;

    public Member(String memberId, String name, String email, String phone, String joinDate) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.joinDate = joinDate;
    }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getJoinDate() { return joinDate; }
    public void setJoinDate(String joinDate) { this.joinDate = joinDate; }

    public String toFileString() {
        return String.format("%s,%s,%s,%s,%s", memberId, name, email, phone, joinDate);
    }

    public static Member fromFileString(String line) {
        String[] parts = line.split(",");
        if (parts.length < 5) return null;
        try {
            String id = parts[0].trim();
            String name = parts[1].trim();
            String email = parts[2].trim();
            String phone = parts[3].trim();
            String date = parts[4].trim();
            return new Member(id, name, email, phone, date);
        } catch (Exception e) {
            return null;
        }
    }
}
