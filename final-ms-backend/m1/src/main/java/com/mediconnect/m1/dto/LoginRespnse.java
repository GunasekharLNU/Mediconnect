package com.mediconnect.m1.dto;

public class LoginRespnse {
    private Long userId;
    private String email;
    private String role;
    private Long patientId;

    public LoginRespnse(Long userId, String email, String role,Long patientId){
        this.email = email;
        this.userId = userId;
        this.role = role;
        this.patientId = patientId;

    }

    public Long getUserId(){
        return userId;
    }
    public String getEmail(){
        return email;
    }
    public String getRole(){
        return role;
    }
    public Long getPatientId(){
        return patientId;
    }
    public void setPatientId(Long patientId) {this.patientId = patientId;}
}
