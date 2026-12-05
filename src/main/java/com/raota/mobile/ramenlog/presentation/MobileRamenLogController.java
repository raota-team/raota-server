package com.raota.mobile.ramenlog.presentation;

import com.raota.mobile.common.cursor.CursorPage;
import com.raota.mobile.common.error.MobileErrorCode;
import com.raota.mobile.common.error.MobileException;
import com.raota.mobile.common.presentation.LoginUser;
import com.raota.mobile.common.presentation.response.MobileApiResponse;
import com.raota.mobile.ramenlog.application.query.MobileRamenLogSort;
import com.raota.mobile.ramenlog.application.result.MobileCreatedRamenLogResult;
import com.raota.mobile.ramenlog.application.result.MobileRamenLogDetailResult;
import com.raota.mobile.ramenlog.application.result.MobileRamenLogSummaryResult;
import com.raota.mobile.ramenlog.application.service.MobileRamenLogQueryService;
import com.raota.mobile.ramenlog.application.service.MobileRamenLogService;
import com.raota.mobile.ramenlog.domain.model.MobileRamenType;
import com.raota.mobile.ramenlog.presentation.request.MobileCreateRamenLogRequest;
import com.raota.mobile.ramenlog.presentation.request.MobileUpdateRamenLogRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/ramen-logs")
@RequiredArgsConstructor
public class MobileRamenLogController {

    private final MobileRamenLogService logs;

    private final MobileRamenLogQueryService queries;

    @GetMapping
    public MobileApiResponse<CursorPage<MobileRamenLogSummaryResult>> feed(
            @LoginUser(required = false) Long userId,
            @RequestParam(defaultValue = "LATEST") MobileRamenLogSort sort,
            @RequestParam(required = false) String ramenType,
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "20") @Min(1) @Max(CursorPage.MAX_SIZE) int size) {
        // 목록에 없는 종류는 일치하는 기록이 없어 피드 인덱스를 끝까지 읽게 되므로 트랜잭션을 열기 전에 거절한다.
        if (ramenType != null && !MobileRamenType.isKnown(ramenType)) {
            throw new MobileException(MobileErrorCode.VALIDATION_ERROR, "라멘 종류를 확인해 주세요.");
        }
        return MobileApiResponse.success(queries.feed(userId, sort, ramenType, shopId, cursor, size));
    }

    @PostMapping
    public ResponseEntity<MobileApiResponse<MobileCreatedRamenLogResult>> create(
            @LoginUser Long userId,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 64) @Pattern(regexp = "[A-Za-z0-9_-]+") String key,
            @Valid @RequestBody MobileCreateRamenLogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MobileApiResponse.success(logs.create(userId, key, request.toCommand())));
    }

    @GetMapping("/{logId}")
    public MobileApiResponse<MobileRamenLogDetailResult> detail(
            @LoginUser(required = false) Long userId, @PathVariable Long logId) {
        return MobileApiResponse.success(logs.detail(logId, userId));
    }

    @PatchMapping("/{logId}")
    public MobileApiResponse<MobileRamenLogDetailResult> update(
            @LoginUser Long userId, @PathVariable Long logId, @Valid @RequestBody MobileUpdateRamenLogRequest request) {
        return MobileApiResponse.success(logs.update(logId, userId, request.toCommand()));
    }

    @DeleteMapping("/{logId}")
    public ResponseEntity<Void> delete(@LoginUser Long userId, @PathVariable Long logId) {
        logs.delete(logId, userId);
        return ResponseEntity.noContent().build();
    }
}
