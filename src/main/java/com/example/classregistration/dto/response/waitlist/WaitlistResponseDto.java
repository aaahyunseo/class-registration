package com.example.classregistration.dto.response.waitlist;

import com.example.classregistration.domain.waitlist.WaitListEntity;
import com.example.classregistration.domain.waitlist.type.WaitlistStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class WaitlistResponseDto {
    private UUID courseId;
    private WaitlistStatus waitListStatus;
    private Long waitOrder;

    public static WaitlistResponseDto of(WaitListEntity waitListEntity, Long waitOrder) {
        return WaitlistResponseDto.builder()
                .courseId(waitListEntity.getCourse().getId())
                .waitListStatus(waitListEntity.getStatus())
                .waitOrder(waitOrder)
                .build();
    }
}
