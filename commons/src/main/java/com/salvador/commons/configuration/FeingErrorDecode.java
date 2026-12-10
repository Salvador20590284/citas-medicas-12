package com.salvador.commons.configuration;

import com.salvador.commons.clients.FeignErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeingErrorDecode {

    @Bean
    ErrorDecoder errorDecoder(){
        return new FeignErrorDecoder();
    }
}
