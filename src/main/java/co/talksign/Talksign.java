package co.talksign;

import co.talksign.errors.TalksignException;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Talksign API client. Thread-safe; create one and reuse it.
 *
 * <pre>{@code
 * Talksign client = Talksign.builder().build(); // reads TALKSIGN_API_KEY
 * RealtimeResponse res = client.speechToSign().realtime(SignRequest.of("Hello!").avatar("arthur"));
 * }</pre>
 */
public final class Talksign {
    /** SDK version. */
    public static final String VERSION = "0.1.0";
    /** Production API host (without /v1). */
    public static final String DEFAULT_BASE_URL = "https://api.talksign.co";

    private static final ObjectMapper JSON = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
            .setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE)
            .setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    final Transport transport;
    private final SpeechToSignService speechToSign;
    private final AvatarsService avatars;
    private final TokensService tokens;
    private final JobsService jobs;
    private final UploadsService uploads;
    private final MeetingsService meetings;
    private final VoiceService voice;
    private final SpeechToSpeechService speechToSpeech;
    private final SignToSpeechService signToSpeech;
    private final ModelsService models;
    private final BalanceService balance;
    private final UsageService usage;

    private Talksign(Builder b) {
        this.transport = new Transport(b);
        this.speechToSign = new SpeechToSignService(transport);
        this.avatars = new AvatarsService(transport);
        this.tokens = new TokensService(transport);
        this.jobs = new JobsService(transport);
        this.uploads = new UploadsService(transport);
        this.meetings = new MeetingsService(transport);
        this.voice = new VoiceService(transport);
        this.speechToSpeech = new SpeechToSpeechService(transport);
        this.signToSpeech = new SignToSpeechService(transport);
        this.models = new ModelsService(transport);
        this.balance = new BalanceService(transport);
        this.usage = new UsageService(transport);
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Shared Jackson mapper used by the SDK (handy for reading {@code JsonNode} fields). */
    public static ObjectMapper json() {
        return JSON;
    }

    public SpeechToSignService speechToSign() { return speechToSign; }
    public AvatarsService avatars() { return avatars; }
    public TokensService tokens() { return tokens; }
    public JobsService jobs() { return jobs; }
    public UploadsService uploads() { return uploads; }
    public MeetingsService meetings() { return meetings; }
    public VoiceService voice() { return voice; }
    public SpeechToSpeechService speechToSpeech() { return speechToSpeech; }
    public SignToSpeechService signToSpeech() { return signToSpeech; }
    public ModelsService models() { return models; }
    public BalanceService balance() { return balance; }
    public UsageService usage() { return usage; }

    /** The API host in use. */
    public String baseUrl() { return transport.baseUrl; }

    /** Builds a {@link Talksign} client. */
    public static final class Builder {
        String apiKey = System.getenv("TALKSIGN_API_KEY");
        String baseUrl = System.getenv("TALKSIGN_BASE_URL");
        Duration timeout = Duration.ofSeconds(60);
        int maxRetries = 2;
        HttpClient httpClient;
        String talksignVersion;
        final Map<String, String> headers = new LinkedHashMap<>();
        Sleeper sleeper = Sleeper.REAL;

        /** Secret key ({@code sk-live-…}). Default: {@code TALKSIGN_API_KEY}. */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /** API host without /v1. Default: {@code TALKSIGN_BASE_URL} or https://api.talksign.co. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** Per-attempt timeout (default 60 s). */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /** Retries for 408 / 429 / 5xx / network errors (default 2). */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = Math.max(0, maxRetries);
            return this;
        }

        /** Custom {@link HttpClient} (proxy, executor, SSL). */
        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        /** Header sent with every request. */
        public Builder header(String name, String value) {
            headers.put(name, value);
            return this;
        }

        /** Dated API version sent as {@code Talksign-Version}. */
        public Builder talksignVersion(String version) {
            this.talksignVersion = version;
            return this;
        }

        Builder sleeper(Sleeper sleeper) {
            this.sleeper = sleeper;
            return this;
        }

        public Talksign build() {
            if (apiKey == null || apiKey.isBlank()) {
                throw new TalksignException(
                        "Missing API key. Call Talksign.builder().apiKey(...) or set the TALKSIGN_API_KEY environment variable.");
            }
            if (baseUrl == null || baseUrl.isBlank()) baseUrl = DEFAULT_BASE_URL;
            baseUrl = baseUrl.replaceAll("/+$", "");
            return new Talksign(this);
        }
    }

    /** Waits between retries (swappable in tests). */
    interface Sleeper {
        Sleeper REAL = d -> Thread.sleep(d.toMillis());

        void sleep(Duration d) throws InterruptedException;
    }
}
