package co.talksign;

import static org.junit.jupiter.api.Assertions.*;

import co.talksign.errors.*;
import co.talksign.models.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class TalksignTest {
    private static JsonNode body(FakeApi.Req r) throws Exception {
        return Talksign.json().readTree(r.body);
    }

    @Test
    void builderDefaultsAndMissingKey() {
        assertThrows(TalksignException.class, () -> Talksign.builder().apiKey("").build());
        Talksign c = Talksign.builder().apiKey("sk-test-x").baseUrl(null).build();
        assertEquals(Talksign.DEFAULT_BASE_URL, c.baseUrl());
        assertEquals("https://staging.example.test", Talksign.builder().apiKey("k").baseUrl("https://staging.example.test//").build().baseUrl());
    }

    @Test
    void realtimeSendsHeadersAndDecodes() throws Exception {
        String json = "{\"success\":true,\"data\":{\"language\":\"asl\",\"avatar\":\"arthur\",\"text\":\"Hello\",\"glosses\":[\"HELLO\"],"
                + "\"playlist\":[{\"gloss\":\"HELLO\",\"url\":\"https://cdn.example.test/HELLO.mp4\",\"in_url\":null,\"active_start_s\":0.2,\"group\":1}],"
                + "\"idle\":{\"url\":\"https://cdn.example.test/_IDLE.mp4\",\"expires_at\":\"2026-11-22T18:00:00Z\"},"
                + "\"expires_at\":\"2026-11-22T18:00:00Z\",\"has_missing\":true,\"new_field\":1},"
                + "\"usage\":{\"type\":\"speech_to_sign\",\"durationSeconds\":1.2,\"costUsd\":0.01,\"walletRemainingUsd\":null}}";
        try (FakeApi api = new FakeApi(r -> FakeApi.Res.json(200, json))) {
            Talksign c = api.client().talksignVersion("2026-11-01").header("X-App", "demo").build();
            RealtimeResponse res = c.speechToSign().realtime(SignRequest.of("Hello").avatar("arthur"));
            assertEquals("HELLO", res.data.glosses.get(0));
            assertEquals("https://cdn.example.test/HELLO.mp4", res.data.playlist.get(0).url);
            assertNull(res.data.playlist.get(0).inUrl);
            assertEquals(0.2, res.data.playlist.get(0).activeStartS);
            assertEquals("https://cdn.example.test/_IDLE.mp4", res.data.idle.url);
            assertEquals(Instant.parse("2026-11-22T18:00:00Z"), res.data.idle.expiresAt);
            assertTrue(res.data.hasMissing);
            assertEquals(0.01, res.usage.costUsd);

            FakeApi.Req r = api.requests.get(0);
            assertEquals("POST", r.method);
            assertEquals("/v1/speech-to-sign/realtime", r.path);
            assertEquals("Bearer sk-test-fake", r.header("Authorization"));
            assertEquals("application/json", r.header("Content-Type"));
            assertTrue(r.header("Idempotency-Key").startsWith("ts-"));
            assertEquals("2026-11-01", r.header("Talksign-Version"));
            assertEquals("demo", r.header("X-App"));
            assertTrue(r.header("User-Agent").startsWith("talksign-java/" + Talksign.VERSION));
            JsonNode b = body(r);
            assertEquals("Hello", b.get("text").asText());
            assertEquals("arthur", b.get("avatar").asText());
            assertFalse(b.has("language"), "nulls are omitted");
        }
    }

    @Test
    void getHasNoIdempotencyKeyAndOptionsApply() throws Exception {
        try (FakeApi api = new FakeApi(r -> FakeApi.Res.json(200, "{\"object\":\"balance\",\"available_usd\":12.5}"))) {
            Talksign c = api.client().build();
            assertEquals(12.5, c.balance().retrieve().availableUsd);
            assertNull(api.requests.get(0).header("Idempotency-Key"));
            c.models().warmup(RequestOptions.builder().idempotencyKey("mine-1").header("X-Trace", "abc").build());
            assertEquals("mine-1", api.requests.get(1).header("Idempotency-Key"));
            assertEquals("abc", api.requests.get(1).header("X-Trace"));
        }
    }

    @Test
    void retriesKeepTheSameIdempotencyKey() throws Exception {
        AtomicInteger n = new AtomicInteger();
        try (FakeApi api = new FakeApi(r -> n.incrementAndGet() < 3
                ? FakeApi.Res.json(503, "{\"error\":{\"code\":\"unavailable\"}}")
                : FakeApi.Res.json(200, "{\"warm\":true,\"ms\":5}"))) {
            WarmupResponse w = api.client().build().models().warmup();
            assertTrue(w.warm);
            assertEquals(3, api.requests.size());
            assertEquals(2, api.sleeps.size());
            String key = api.requests.get(0).header("Idempotency-Key");
            api.requests.forEach(r -> assertEquals(key, r.header("Idempotency-Key")));
            Duration first = api.sleeps.get(0);
            assertTrue(first.toMillis() >= 375 && first.toMillis() <= 500, first.toString());
            assertTrue(api.sleeps.get(1).toMillis() >= 750);
        }
    }

    @Test
    void rateLimitHonoursRetryAfterThenThrows() throws Exception {
        try (FakeApi api = new FakeApi(r -> FakeApi.Res.json(429,
                "{\"error\":{\"code\":\"rate_limited\",\"message\":\"slow down\"},\"request_id\":\"req_1\"}").header("Retry-After", "3"))) {
            RateLimitException e = assertThrows(RateLimitException.class, () -> api.client().build().balance().retrieve());
            assertEquals(429, e.statusCode());
            assertEquals("rate_limited", e.code());
            assertEquals("req_1", e.requestId());
            assertEquals(Duration.ofSeconds(3), e.retryAfter().orElseThrow());
            assertTrue(e.getMessage().contains("slow down"));
            assertEquals(3, api.requests.size());
            assertEquals(List.of(Duration.ofSeconds(3), Duration.ofSeconds(3)), api.sleeps);
        }
    }

    @Test
    void retryDecisions() throws Exception {
        Object[][] cases = {
                {400, null, "invalid_parameter", false},
                {409, null, "conflict", false},
                {409, null, "idempotency_in_progress", true},
                {501, null, "not_available", false},
                {500, "false", null, false},
                {400, "true", null, true},
                {408, null, null, true},
        };
        for (Object[] tc : cases) {
            try (FakeApi api = new FakeApi(r -> {
                FakeApi.Res res = FakeApi.Res.json((int) tc[0], "{\"error\":{\"code\":\"" + tc[2] + "\"}}");
                return tc[1] == null ? res : res.header("X-Should-Retry", (String) tc[1]);
            })) {
                Talksign c = api.client().build();
                assertThrows(ApiException.class, () -> c.jobs().get("job_1", RequestOptions.builder().maxRetries(1).build()));
                assertEquals((boolean) tc[3], api.requests.size() == 2, "case " + tc[0] + "/" + tc[1] + "/" + tc[2]);
            }
        }
    }

    @Test
    void statusMapsToTypedExceptions() throws Exception {
        Object[][] cases = {
                {400, BadRequestException.class}, {422, BadRequestException.class}, {401, AuthenticationException.class},
                {402, InsufficientBalanceException.class}, {403, PermissionDeniedException.class}, {404, NotFoundException.class},
                {418, ApiException.class},
        };
        for (Object[] tc : cases) {
            int status = (int) tc[0];
            try (FakeApi api = new FakeApi(r -> FakeApi.Res.json(status,
                    "{\"success\":false,\"code\":\"x_code\",\"message\":\"nope\",\"param\":\"text\"}"))) {
                ApiException e = assertThrows(ApiException.class, () -> api.client().build().avatars().get("arthur"));
                assertEquals(tc[1], e.getClass());
                assertEquals(status, e.statusCode());
                assertEquals("x_code", e.code());
                assertEquals("text", e.param());
                assertTrue(e.getMessage().startsWith(status + " nope"));
            }
        }
    }

    @Test
    void pathIsEscaped() throws Exception {
        try (FakeApi api = new FakeApi(r -> FakeApi.Res.json(200, "{}"))) {
            api.client().build().avatars().get("a/b c");
            assertEquals("/v1/avatars/a%2Fb%20c", api.requests.get(0).rawPath);
        }
    }

    @Test
    void connectionErrorAndTimeout() throws Exception {
        Talksign dead = Talksign.builder().apiKey("sk-test-fake").baseUrl("http://127.0.0.1:1").maxRetries(1).sleeper(d -> {}).build();
        assertThrows(ApiConnectionException.class, () -> dead.balance().retrieve());

        try (FakeApi api = new FakeApi(r -> {
            FakeApi.Res res = FakeApi.Res.json(200, "{}");
            res.delayMs = 1500;
            return res;
        })) {
            Talksign c = api.client().build();
            assertThrows(ApiTimeoutException.class, () -> c.balance().retrieve(
                    RequestOptions.builder().timeout(Duration.ofMillis(100)).maxRetries(0).build()));
        }
    }

    @Test
    void tokensCreate() throws Exception {
        try (FakeApi api = new FakeApi(r -> FakeApi.Res.json(201,
                "{\"object\":\"token\",\"token\":\"tst_abc\",\"expires_at\":\"2026-11-29T12:10:00Z\",\"expires_in\":600,"
                        + "\"scopes\":[\"sign:realtime\",\"avatars:read\"],\"allowed_origins\":[\"https://app.example.com\"]}"))) {
            Token t = api.client().build().tokens().create(
                    TokenCreateParams.builder().expiresIn(600).allowedOrigins(List.of("https://app.example.com")));
            assertEquals("tst_abc", t.token);
            assertEquals(600, t.expiresIn);
            assertEquals(Instant.parse("2026-11-29T12:10:00Z"), t.expiresAt);
            assertEquals(List.of("sign:realtime", "avatars:read"), t.scopes);
            FakeApi.Req r = api.requests.get(0);
            assertEquals("/v1/tokens", r.path);
            JsonNode b = body(r);
            assertEquals(600, b.get("expires_in").asInt());
            assertEquals("https://app.example.com", b.get("allowed_origins").get(0).asText());
            assertFalse(b.has("scopes"));

            api.client().build().tokens().create(null);
            assertEquals("{}", api.requests.get(1).bodyText());
        }
    }

    @Test
    void avatarsCarryIdle() throws Exception {
        String a = "{\"id\":\"arthur\",\"name\":\"Arthur\",\"is_preset\":true,\"languages\":[\"asl\"],\"status\":\"ready\","
                + "\"idle\":{\"url\":\"https://cdn.example.test/arthur_IDLE.mp4\",\"expires_at\":\"2026-11-29T18:00:00Z\"}}";
        try (FakeApi api = new FakeApi(r -> r.path.equals("/v1/avatars")
                ? FakeApi.Res.json(200, "{\"success\":true,\"data\":{\"system_avatars\":[" + a + "],\"custom_avatars\":[],\"total\":1}}")
                : FakeApi.Res.json(200, "{\"success\":true,\"data\":" + a + "}"))) {
            Talksign c = api.client().build();
            assertEquals("https://cdn.example.test/arthur_IDLE.mp4", c.avatars().get("arthur").data.idle.url);
            AvatarList list = c.avatars().list();
            assertEquals(1, list.data.total);
            assertTrue(list.data.systemAvatars.get(0).isPreset);
            assertNotNull(list.data.systemAvatars.get(0).idle);
        }
    }

    @Test
    void avatarCreateIsMultipart() throws Exception {
        try (FakeApi api = new FakeApi(r -> FakeApi.Res.json(201, "{\"success\":true,\"data\":{\"id\":\"av_1\",\"status\":\"processing\"}}"))) {
            AvatarResponse res = api.client().build().avatars().create(
                    FilePart.of("JPEGDATA".getBytes(StandardCharsets.UTF_8), "me.jpg", "image/jpeg"), "Me", true);
            assertEquals("av_1", res.data.id);
            FakeApi.Req r = api.requests.get(0);
            assertTrue(r.header("Content-Type").startsWith("multipart/form-data; boundary="));
            String b = r.bodyText();
            assertTrue(b.contains("name=\"file\"; filename=\"me.jpg\""));
            assertTrue(b.contains("Content-Type: image/jpeg\r\n\r\nJPEGDATA\r\n"));
            assertTrue(b.contains("name=\"name\"\r\n\r\nMe\r\n"));
            assertTrue(b.contains("name=\"strict\"\r\n\r\ntrue\r\n"));
        }
    }

    @Test
    void binaryEndpoints() throws Exception {
        try (FakeApi api = new FakeApi(r -> {
            FakeApi.Res res = FakeApi.Res.json(r.path.equals("/v1/voice") ? 200 : 206, r.path.equals("/v1/voice") ? "ID3mp3" : "mp4bytes");
            res.contentType = r.path.equals("/v1/voice") ? "audio/mpeg" : "video/mp4";
            return res;
        })) {
            Talksign c = api.client().build();
            assertEquals("ID3mp3", new String(c.voice().create(VoiceRequest.of("hi")), StandardCharsets.UTF_8));
            assertEquals("audio/mpeg", api.requests.get(0).header("Accept"));
            assertEquals("mp3", body(api.requests.get(0)).get("response_format").asText());
            try (InputStream in = c.speechToSign().video("req_1", RequestOptions.builder().header("Range", "bytes=0-3").build())) {
                assertEquals("mp4bytes", new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
            assertEquals("bytes=0-3", api.requests.get(1).header("Range"));
            assertEquals("/v1/speech-to-sign/video/req_1", api.requests.get(1).path);
        }
    }

    @Test
    void jobsWaitListAndCreate() throws Exception {
        AtomicInteger n = new AtomicInteger();
        try (FakeApi api = new FakeApi(r -> {
            if (r.path.equals("/v1/jobs") && r.method.equals("GET")) {
                return FakeApi.Res.json(200, "{\"object\":\"list\",\"data\":[{\"id\":\"job_1\"}],\"has_more\":true}");
            }
            if (r.method.equals("POST")) return FakeApi.Res.json(202, "{\"id\":\"job_2\",\"status\":\"queued\"}");
            String status = n.incrementAndGet() >= 2 ? "succeeded" : "processing";
            return FakeApi.Res.json(200, "{\"id\":\"job_1\",\"object\":\"job\",\"status\":\"" + status + "\",\"result\":{\"video_url\":\"https://cdn.example.test/v.mp4\"}}");
        })) {
            Talksign c = api.client().build();
            Job job = c.jobs().waitFor("job_1", Duration.ofMillis(10), Duration.ofSeconds(5));
            assertTrue(job.isDone());
            assertEquals("https://cdn.example.test/v.mp4", job.result.get("video_url").asText());

            Page<Job> page = c.jobs().list(ListParams.create().limit(5).startingAfter("job_0"));
            assertTrue(page.hasMore);
            assertEquals("job_1", page.data.get(0).id);
            assertEquals("limit=5&starting_after=job_0", api.requests.get(api.requests.size() - 1).query);

            c.jobs().create(JobCreateParams.of("captions").videoUploadId("up_1"));
            JsonNode b = body(api.requests.get(api.requests.size() - 1));
            assertEquals("captions", b.get("type").asText());
            assertEquals("up_1", b.get("video_upload_id").asText());
            assertFalse(b.has("text"));
        }
    }

    @Test
    void usageQueryStudioAsyncAndSignToSpeech() throws Exception {
        try (FakeApi api = new FakeApi(r -> r.path.equals("/v1/sign-to-speech")
                ? FakeApi.Res.json(503, "{\"error\":{\"code\":\"not_available\"}}")
                : FakeApi.Res.json(200, "{\"object\":\"list\",\"data\":[]}"))) {
            Talksign c = api.client().build();
            c.usage().list(ListParams.create().from(Instant.parse("2026-11-01T00:00:00Z")).limit(10));
            assertEquals("limit=10&from=2026-11-01T00%3A00%3A00Z", api.requests.get(0).query);
            c.speechToSign().studioAsync(SignRequest.of("Hi"));
            assertEquals("async=true", api.requests.get(1).query);
            assertThrows(ApiException.class, () -> c.signToSpeech().create(null));
            assertEquals(3, api.requests.size(), "sign-to-speech is never retried");
        }
    }

    @Test
    void retryAfterParsingAndBackoffCap() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        assertEquals(Duration.ofMillis(1500), RetryAfter.parse("1.5", now).orElseThrow());
        assertEquals(Duration.ofSeconds(10), RetryAfter.parse("Thu, 1 Jan 2026 00:00:10 GMT", now).orElseThrow());
        assertTrue(RetryAfter.parse("soon", now).isEmpty());
        assertTrue(Transport.backoff(0, java.util.Optional.of(Duration.ofSeconds(120))).toMillis() <= 500);
        assertTrue(Transport.backoff(10, java.util.Optional.empty()).toMillis() <= 8000);
    }
}
