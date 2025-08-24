package rabbit_mq.rabbit_mq_generic.entity;

import jakarta.persistence.*;
import rabbit_mq.rabbit_mq_generic.customAnnotation.MessageType;

@Entity
@MessageType("User_Information")
@Table(name = "USER_INFO")
public class UserCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;

    public UserCredential() {
    }
    public UserCredential(String name, String email) {
        this.name = name;
        this.email = email;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
