package ec.edu.udla.sriant.common;

import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoint de salud del backend y verificacion de conectividad con Upstash Redis.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final StringRedisTemplate redisTemplate;

    public HealthController(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("timestamp", Instant.now().toString());

        try {
            String ping = redisTemplate.execute((RedisConnection conn) -> conn.ping());
            body.put("redis", "UP");
            body.put("redisPing", ping != null ? ping : "OK");
        } catch (Exception ex) {
            body.put("redis", "DOWN");
            body.put("redisError", ex.getMessage());
        }

        return ResponseEntity.ok(body);
    }
}
