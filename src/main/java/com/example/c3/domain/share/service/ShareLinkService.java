package com.example.c3.domain.share.service;

import com.example.c3.domain.session.dto.ResultResponseDto;
import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionStatus;
import com.example.c3.domain.session.repository.SessionRepository;
import com.example.c3.domain.share.dto.CreateShareLinkRequestDto;
import com.example.c3.domain.share.dto.ShareLinkResponseDto;
import com.example.c3.domain.share.dto.SharedResultResponseDto;
import com.example.c3.domain.share.entity.ShareLink;
import com.example.c3.domain.share.repository.ShareLinkRepository;
import com.example.c3.global.code.status.ErrorStatus;
import com.example.c3.global.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ShareLinkService {

    private final ShareLinkRepository shareLinkRepository;
    private final SessionRepository sessionRepository;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private static final String TOKEN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int TOKEN_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 공유 링크 생성
     */
    @Transactional
    public ShareLinkResponseDto createShareLink(CreateShareLinkRequestDto request) {
        // 세션 조회
        Session session = sessionRepository.findBySessionIdWithEvents(request.getSessionId())
                .orElseThrow(() -> new GeneralException(ErrorStatus.SESSION_NOT_FOUND));

        // 분석 완료된 세션인지 확인
        if (session.getStatus() != SessionStatus.ANALYZED) {
            throw new GeneralException(ErrorStatus.SESSION_NOT_ANALYZED);
        }

        // 고유 토큰 생성
        String shareToken = generateUniqueToken();

        // 만료 시간 설정
        LocalDateTime expiresAt = null;
        if (request.getExpiresInHours() != null && request.getExpiresInHours() > 0) {
            expiresAt = LocalDateTime.now().plusHours(request.getExpiresInHours());
        }

        // ShareLink 생성
        ShareLink shareLink = ShareLink.builder()
                .shareToken(shareToken)
                .session(session)
                .expiresAt(expiresAt)
                .isActive(true)
                .viewCount(0)
                .build();

        shareLinkRepository.save(shareLink);

        log.info("Share link created: token={}, sessionId={}, expiresAt={}",
                shareToken, request.getSessionId(), expiresAt);

        return ShareLinkResponseDto.from(shareLink, baseUrl);
    }

    /**
     * 공유 링크로 결과 조회
     */
    @Transactional
    public SharedResultResponseDto getSharedResult(String shareToken) {
        ShareLink shareLink = shareLinkRepository.findByShareTokenWithSession(shareToken)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SHARE_LINK_NOT_FOUND));

        // 유효성 검사
        if (!shareLink.getIsActive()) {
            throw new GeneralException(ErrorStatus.SHARE_LINK_INACTIVE);
        }

        if (shareLink.isExpired()) {
            throw new GeneralException(ErrorStatus.SHARE_LINK_EXPIRED);
        }

        // 조회 수 증가
        shareLink.incrementViewCount();
        shareLinkRepository.save(shareLink);

        // 분석 결과 생성
        ResultResponseDto result = ResultResponseDto.from(shareLink.getSession());

        log.info("Share link accessed: token={}, viewCount={}", shareToken, shareLink.getViewCount());

        return SharedResultResponseDto.from(shareLink, result);
    }

    /**
     * 세션의 공유 링크 목록 조회
     */
    public List<ShareLinkResponseDto> getShareLinksBySessionId(String sessionId) {
        List<ShareLink> shareLinks = shareLinkRepository.findBySessionId(sessionId);

        return shareLinks.stream()
                .map(sl -> ShareLinkResponseDto.from(sl, baseUrl))
                .collect(Collectors.toList());
    }

    /**
     * 공유 링크 삭제 (비활성화)
     */
    @Transactional
    public void deleteShareLink(String shareToken) {
        ShareLink shareLink = shareLinkRepository.findByShareToken(shareToken)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SHARE_LINK_NOT_FOUND));

        shareLink.deactivate();
        shareLinkRepository.save(shareLink);

        log.info("Share link deactivated: token={}", shareToken);
    }

    /**
     * 공유 링크 정보 조회
     */
    public ShareLinkResponseDto getShareLinkInfo(String shareToken) {
        ShareLink shareLink = shareLinkRepository.findByShareToken(shareToken)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SHARE_LINK_NOT_FOUND));

        return ShareLinkResponseDto.from(shareLink, baseUrl);
    }

    /**
     * 고유 토큰 생성
     */
    private String generateUniqueToken() {
        String token;
        do {
            token = generateRandomToken();
        } while (shareLinkRepository.existsByShareToken(token));

        return token;
    }

    /**
     * 랜덤 토큰 생성
     */
    private String generateRandomToken() {
        StringBuilder sb = new StringBuilder(TOKEN_LENGTH);
        for (int i = 0; i < TOKEN_LENGTH; i++) {
            sb.append(TOKEN_CHARS.charAt(RANDOM.nextInt(TOKEN_CHARS.length())));
        }
        return sb.toString();
    }
}
