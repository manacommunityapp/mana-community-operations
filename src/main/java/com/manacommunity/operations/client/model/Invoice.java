package com.manacommunity.operations.client.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id")
    private Long communityId;

    private String status;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    private BigDecimal amount;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    public BigDecimal getTotalAmount() {
        return totalAmount != null ? totalAmount : (amount != null ? amount : BigDecimal.ZERO);
    }
}
