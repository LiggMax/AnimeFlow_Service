package com.ligg.flowclient.service;

import com.ligg.api.bangumiapi.BangumiClientImpl;
import com.ligg.common.exception.BangumiCollectionWriteDeferredException;
import com.ligg.common.thirdparty.bangumi.request.UpdateCollectionBody;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class BangumiCollectionWriteCooldownTest {

    @Test
    void rateLimitedWriteDefersOtherTokensUntilRetryAfter() {
        var requests = new AtomicInteger();
        var webClient = WebClient.builder().exchangeFunction(request -> {
            requests.incrementAndGet();
            return Mono.just(ClientResponse.create(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, "120")
                    .build());
        }).build();
        var client = new BangumiClientImpl(webClient, 5);
        var body = mock(UpdateCollectionBody.class);

        var limited = assertThrows(BangumiCollectionWriteDeferredException.class,
                () -> client.updateCollection("first-token", 1, body));
        var deferred = assertThrows(BangumiCollectionWriteDeferredException.class,
                () -> client.updateCollection("second-token", 2, body));

        assertThat(deferred.getRetryAt()).isEqualTo(limited.getRetryAt());
        assertThat(requests.get()).isEqualTo(1);
    }
}
