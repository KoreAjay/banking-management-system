package com.ajay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_holder",nullable = false,length = 100)
    private String name;

    @Column(name = "account_number",nullable = false,unique = true,length = 20)
    private String accountNumber;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "created_at",updatable = false)
    private LocalDate createdAt;

    @PrePersist
    public void onCreate(){
        this.createdAt=LocalDate.now();

        if (this.balance==null){
            this.balance= BigDecimal.ZERO;
        }
    }

}
