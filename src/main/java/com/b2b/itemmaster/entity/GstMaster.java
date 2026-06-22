package com.b2b.itemmaster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "gst_master")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GstMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gst_id")
    private Long gstId;

    @Column(name = "hsn_code", unique = true, length = 20)
    private String hsnCode;

    @Column(name = "gst_rate", precision = 5, scale = 2)
    private BigDecimal gstRate;
}
