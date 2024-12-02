package be.kdg.enviroalert.presentation.viewmodel;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class UserViewModel {

    private Long id;

    @NotBlank(message = "Username is mandatory!")
    @Size(min = 3, max = 50, message = "Username must be between 3-50 characters!")
    private String username;

    @NotBlank(message = "Email is mandatory!")
    @Email(message = "Email should be valid!")
    private String email;

    @NotNull(message = "Date of Birth is mandatory!")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender cannot be null!")
    private String gender;

    public UserViewModel() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    @Override
    public String toString() {
        return "UserViewModel{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", gender='" + gender + '\'' +
                '}';
    }
}
