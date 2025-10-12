package io.tarissa.sidating_app_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Posts {

    private UUID id;           
    private UUID userProfileId; 
    private UserProfile userProfile; 
    private String imageUrl;  
    private String caption;      
    private LocalDate createdAt;   

}
