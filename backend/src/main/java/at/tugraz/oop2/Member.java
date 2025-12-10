package at.tugraz.oop2;

public class Member
{
    private long ref;
    private String type;
    private String role;

    public Member(long ref_, String type_, String role_)
    {
        this.ref = ref_;
        this.type = type_;
        this.role = role_;
    }

    public long getRef()
    {
        return ref;
    }

    public String getType()
    {
        return type;
    }

    public String getRole()
    {
        return role;
    }
}
