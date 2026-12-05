package com.raota.mobile.ramenlog.domain.model;

import java.util.Set;

/** 기록에 저장하고 피드에서 거를 수 있는 라멘 종류 이름이다. */
public final class MobileRamenType {

    private static final Set<String> NAMES =
            Set.of("쇼유", "돈코츠", "이에케", "시오", "미소", "토리파이탄", "니보시", "지로", "츠케멘", "탄탄멘", "마제소바", "아부라소바", "기타");

    private MobileRamenType() {}

    public static boolean isKnown(String name) {
        return NAMES.contains(name);
    }
}
