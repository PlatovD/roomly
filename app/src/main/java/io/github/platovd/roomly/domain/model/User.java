package io.github.platovd.roomly.domain.model;

import io.github.platovd.roomly.orm.annotation.Table;
import java.util.UUID;

@Table("User")
public class User extends BaseEntity {

    private String fullName;
    private String email;
    private String department;

    protected User() {
    }

    public User(UUID id, String fullName, String email, String department) {
        super(id);
        this.fullName = fullName;
        this.email = email;
        this.department = department;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return "User{" +
                "fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", department='" + department + '\'' +
                '}';
    }
}