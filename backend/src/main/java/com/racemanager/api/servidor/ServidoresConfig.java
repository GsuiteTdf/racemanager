package com.racemanager.api.servidor;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** Registra {@link ServidoresProperties} (configuración confiable de servidores). */
@Configuration
@EnableConfigurationProperties(ServidoresProperties.class)
public class ServidoresConfig { }
