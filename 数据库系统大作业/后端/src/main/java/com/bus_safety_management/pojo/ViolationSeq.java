package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;

/** 系统自动维护，禁止手动插入 */
@Data
@Entity
@Table(name = "violation_seq")
public class ViolationSeq {
    @Id
    @Column(name = "seq_date", nullable = false)
    private LocalDate seqDate;

    @Column(name = "current_seq", nullable = false, insertable = false)
    private Integer currentSeq; // 🚫 系统自动维护，禁止插入
}