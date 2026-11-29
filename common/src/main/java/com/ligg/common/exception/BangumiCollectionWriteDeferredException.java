package com.ligg.common.exception;

import lombok.Getter;

import java.time.Instant;

@Getter
public class BangumiCollectionWriteDeferredException extends BangumiUpstreamException {

    private final Instant retryAt;

    public BangumiCollectionWriteDeferredException(Instant retryAt, Throwable cause) {
        super("Bangumi 收藏写入暂缓", cause);
        this.retryAt = retryAt;
    }

}
