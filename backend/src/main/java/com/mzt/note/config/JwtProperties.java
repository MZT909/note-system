package com.mzt.note.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置，对应 application.yml 中的 note.jwt
 */
@Data
@Component
@ConfigurationProperties(prefix = "note.jwt")
public class JwtProperties {

    /** 签名密钥 */
    private String secret;

    /** token 有效期（小时） */
    private long expireHours = 24;
}
