package com.ligg.flowclient.service;

import com.ligg.common.entity.UserOauthEntity;
import org.jspecify.annotations.Nullable;

/**
 * Bangumi OAuth 绑定与 token 持久化；不含上游调用与 401 重试（见 {@link BangumiOAuthExecutor}）。
 */
public interface BangumiOAuthTokenService {

    /**
     * 获取用户的 Bangumi 绑定记录，包含尚无 access_token 的记录。
     */
    @Nullable UserOauthEntity findBangumiBinding(Long userId);

    /**
     * 使用 refresh_token 刷新 Bangumi access_token 并写回 user_oauth。
     */
    void refreshBangumiAccessToken(UserOauthEntity oauth);
}
