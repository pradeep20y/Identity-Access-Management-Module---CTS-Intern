package com.project.bedmaster.entity;

//import com.project.bedmaster.entity.UserRole;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "users") // "user" is often a reserved keyword in SQL, so "users" is safer
@Data // Generates getters, setters, toString, equals, and hashCode via Lombok
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING) // Saves the enum name (e.g., "ADMIN") as a string in the DB
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "phone_number", nullable = false, unique = true)
    private String phone;

    @Column(nullable = false, length = 255)
    private String password;

    public User(String name,String password,UserRole role,String email,String phone) {
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
        this.name = name;
    }
}