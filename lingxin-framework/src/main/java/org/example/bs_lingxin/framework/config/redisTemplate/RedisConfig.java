package org.example.bs_lingxin.framework.config.redisTemplate;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    @Bean
    public RedisTemplate<String,Object> redisTemplate(RedisConnectionFactory connectionFactory){
        RedisTemplate<String,Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);           //用yml里配置好的连接
        template.setKeySerializer(new StringRedisSerializer());     //key保持可读
        template.setHashKeySerializer(new StringRedisSerializer());

        GenericJacksonJsonRedisSerializer jsonRedisSerializer = GenericJacksonJsonRedisSerializer.builder()
            .enableUnsafeDefaultTyping()                            //JSON里写入@class
            .build();
        template.setValueSerializer(jsonRedisSerializer);           //value自动转JSON
        template.setHashValueSerializer(jsonRedisSerializer);

        template.afterPropertiesSet();                              //手动初始化
        return template;
    }
}
