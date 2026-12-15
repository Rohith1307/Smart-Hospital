package com.medicore.dto.request;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class RegisterRequest {
    @NotBlank(message="Full name is required") @Size(min=2,max=100)
    private String fullName;
    @NotBlank(message="Email is required")
    @Email(message="Use a valid email address")
    @Pattern(regexp="^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message="Use a valid email address")
    private String email;
    @NotBlank(message="Password is required")
    @Pattern(regexp="^[A-Za-z](?=[A-Za-z0-9@]*@)[A-Za-z0-9@]{6,99}$",
             message="Password must start with a letter, contain @, use only letters, numbers or @, and be at least 7 characters")
    private String password;
    @Pattern(regexp="^[+]?[0-9]{7,15}$", message="Invalid phone number")
    private String phone;
    @NotNull(message="Date of birth is required") @Past
    private LocalDate dateOfBirth;
    public String getFullName(){return fullName;} public void setFullName(String v){this.fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){this.email=v;}
    public String getPassword(){return password;} public void setPassword(String v){this.password=v;}
    public String getPhone(){return phone;} public void setPhone(String v){this.phone=v;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){this.dateOfBirth=v;}
}
