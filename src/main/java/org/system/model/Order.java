package org.system.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;

import java.time.Instant;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Getter
    public enum STATUS{
        UNPAID("待付款"),
        PAID("已付款"),
        CANCELED("已取消");

        private final String description;
        STATUS(String description) {
            this.description = description;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private STATUS status = STATUS.UNPAID;

    @Column(name = "create_time")
    private Instant create_time = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchandise_id")
    private Merchandise merchandise;

    @Column(name = "quantity")
    private Integer quantity;

}
