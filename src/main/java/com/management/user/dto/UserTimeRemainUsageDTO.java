package com.management.user.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Setter
@Getter
public class UserTimeRemainUsageDTO {
    private Integer remainMinutesTime;
    private Integer remainSecondsTime;
}
