package com.example.classregistration.dto.response.waitlist;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class WaitlistResponseData {
    private List<WaitlistResponseDto> waitlist;

    public static WaitlistResponseData of(List<WaitlistResponseDto> waitlistResponseDtos) {
        return WaitlistResponseData.builder()
                .waitlist(waitlistResponseDtos)
                .build();
    }
}
