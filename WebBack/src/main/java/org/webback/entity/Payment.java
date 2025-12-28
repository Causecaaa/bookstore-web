package org.webback.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private String payMethod;   // 支付方式，例如：支付宝，微信，信用卡
    private String payStatus;   // 支付状态，例如：成功、失败、待支付
    private LocalDateTime payTime;

    private String transactionId; // 第三方支付流水号

    // getter/setter
    // ...
}
