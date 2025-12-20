package com.example.c3.global.code.status;

import com.example.c3.global.code.BaseErrorCode;
import com.example.c3.global.code.ErrorReasonDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorStatus implements BaseErrorCode {

    // 공통 에러
    _INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON500", "서버 에러, 관리자에게 문의 바랍니다."),
    _BAD_REQUEST(HttpStatus.BAD_REQUEST, "COMMON400", "잘못된 요청입니다."),
    _UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "COMMON401", "인증이 필요합니다."),
    _FORBIDDEN(HttpStatus.FORBIDDEN, "COMMON403", "금지된 요청입니다."),
    _NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON404", "리소스를 찾을 수 없습니다."),

    // 입력값 검증 관련 에러
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON407", "입력값이 올바르지 않습니다."),
    MISSING_PARAMETER(HttpStatus.BAD_REQUEST, "COMMON408", "필수 파라미터가 누락되었습니다."),

    // Rate Limiting 에러
    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "RATE429", "요청 한도를 초과했습니다."),

    // Session 관련 에러
    SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "SESSION4001", "세션을 찾을 수 없습니다."),
    SESSION_NOT_ANALYZED(HttpStatus.BAD_REQUEST, "SESSION4002", "아직 분석이 완료되지 않은 세션입니다."),
    SESSION_ALREADY_ANALYZED(HttpStatus.BAD_REQUEST, "SESSION4003", "이미 분석이 완료된 세션입니다."),

    // AI 협업 타입 관련 에러
    AI_COLLABORATION_TYPE_NOT_FOUND(HttpStatus.NOT_FOUND, "AITYPE4001", "해당 AI 협업 유형을 찾을 수 없습니다."),
    AI_COLLABORATION_TYPE_CONTENT_NOT_FOUND(HttpStatus.NOT_FOUND, "AITYPE4002", "해당 AI 협업 유형의 콘텐츠를 찾을 수 없습니다."),

    // 공유 링크 관련 에러
    SHARE_LINK_NOT_FOUND(HttpStatus.NOT_FOUND, "SHARE4001", "공유 링크를 찾을 수 없습니다."),
    SHARE_LINK_EXPIRED(HttpStatus.GONE, "SHARE4002", "만료된 공유 링크입니다."),
    SHARE_LINK_INACTIVE(HttpStatus.GONE, "SHARE4003", "비활성화된 공유 링크입니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;

    @Override
    public ErrorReasonDTO getReason() {
        return ErrorReasonDTO.builder()
                .message(message)
                .code(code)
                .isSuccess(false)
                .build();
    }

    @Override
    public ErrorReasonDTO getReasonHttpStatus() {
        return ErrorReasonDTO.builder()
                .message(message)
                .code(code)
                .isSuccess(false)
                .httpStatus(httpStatus)
                .build();
    }
}
