package be.kdg.enviroalert.presentation.viewmodel;

import be.kdg.enviroalert.domain.Gender;
import jakarta.validation.constraints.*;

public class UserViewModel {

    private Long id;

    @NotBlank(message = "Username is mandatory!")
    @Size(min = 3, max = 50, message = "Username must be between 3-50 characters!")
    private String username;

    @NotBlank(message = "Email is mandatory!")
    @Email(message = "Email should be valid!")
    private String email;

    @NotBlank(message = "Password is mandatory!")
    @Min(value = 6, message = "Password should at least have 6 characters")
    @Max(value = 20, message = "Password exceeds the limit!")
    private String password;

    @NotBlank(message = "Re-entered password is mandatory!")
    private String rePassword;

    @NotNull(message = "Gender cannot be null!")
    private Gender gender;


    public UserViewModel() {
    }

    public UserViewModel(String username, String email, String password, String rePassword, Gender gender) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.rePassword = rePassword;
        this.gender = gender;
    }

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRePassword() {
        return rePassword;
    }

    public void setRePassword(String rePassword) {
        this.rePassword = rePassword;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    @Override
    public String toString() {
        return "UserViewModel{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", rePassword='" + rePassword + '\'' +
                ", gender=" + gender +
                '}';
    }
}
