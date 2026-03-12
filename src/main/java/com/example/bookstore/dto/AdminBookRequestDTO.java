package com.example.bookstore.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminBookRequestDTO {
    private String title;
    private String author;
    private Double price;
    private String description;
    private Long categoryId;
    private String coverURL;
}