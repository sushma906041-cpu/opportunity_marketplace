package main.java.com.platform.ecom.store.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import main.java.com.platform.ecom.auth.entity.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table (name = "store")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //db used in relationship

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false)
    private String email; //stor e owner email

    // Public identifier sent by the frontend.
    @Column(name = "store_key", nullable = false, unique = true,
            updatable = false, length = 36)
    private String storeKey;  //public identifier used by frontend

    @Column(nullable = false, unique = true, length = 100)
    private String slug;   //Redable store idntifier such as fashion-store

    @Column(length = 255)
    private String domain;  //Optional custom domain, for example shop.example.com.

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StoreStatus status = StoreStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "store")
    private List<User> users = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (storeKey == null) {
            storeKey = UUID.randomUUID().toString();
        }

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
