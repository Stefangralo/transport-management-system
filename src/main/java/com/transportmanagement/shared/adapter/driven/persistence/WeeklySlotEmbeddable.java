package com.transportmanagement.shared.adapter.driven.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.DayOfWeek;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class WeeklySlotEmbeddable {

    @Enumerated(EnumType.STRING)
    @Column(name = "weekday")
    private DayOfWeek day;
    @Column(name = "starts_at")
    private LocalTime from;
    @Column(name = "ends_at")
    private LocalTime to;
}
