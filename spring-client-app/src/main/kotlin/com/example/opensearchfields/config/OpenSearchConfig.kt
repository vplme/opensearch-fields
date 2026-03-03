package com.example.opensearchfields.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.web.client.RestClient

@Configuration
class OpenSearchConfig(@Value("\${opensearch.url}") private val url: String) {

    @Bean
    fun restClient(): RestClient = RestClient.builder()
        .baseUrl(url)
        .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
        .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
        .build()
}
