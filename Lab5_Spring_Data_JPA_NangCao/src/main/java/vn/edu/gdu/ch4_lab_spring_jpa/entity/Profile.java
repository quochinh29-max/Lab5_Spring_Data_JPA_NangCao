package vn.edu.gdu.ch4_lab_spring_jpa.entity;
import jakarta.persistence.*;
import vn.edu.gdu.ch4_lab_spring_jpa.entity.User;

@Entity
@Table(name = "profiles")
public class Profile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "bio", length = 500)
    private String bio;
    @Column(name = "avatar_url")
    private String avatarUrl;
    @OneToOne(mappedBy = "profile")
    private User user;
    protected Profile() {}
    public Profile(String bio, String avatarUrl) {
        this.bio = bio;
        this.avatarUrl = avatarUrl;
    }
    // Getters/Setters...
}
