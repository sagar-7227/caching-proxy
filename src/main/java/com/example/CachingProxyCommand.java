package com.example;

import java.util.Map;

import org.springframework.boot.SpringApplication;

import com.example.cache.CacheManager;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "caching-proxy", mixinStandardHelpOptions = true, description = "Starts a caching proxy server or clears the cache")
public class CachingProxyCommand implements Runnable {

    @Option(names = "--port", description = "Port for proxy server")
    private Integer port;

    @Option(names = "--origin", description = "Origin server URL")
    private String origin;

    @Option(names = "--clear-cache", description = "Clear the cache", defaultValue = "false")
    private boolean clearCache;

    @Override
    public void run() {
        if (clearCache) {
            CacheManager.clear();
            System.out.println("✅ Cache cleared!");
            return;
        }

        if (port == null || origin == null) {
            System.err.println("❌ Missing required options: --port and --origin");
            return;
        }

        SpringApplication app = new SpringApplication(CachingProxyApplication.class);
        app.setDefaultProperties(Map.of(
            "server.port", port.toString(),
            "origin.url", origin
    ));
        app.run();
        System.out.printf("🚀 Caching Proxy started on port %d, forwarding to %s%n", port, origin);

        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CachingProxyCommand()).execute(args);
        System.exit(exitCode);
    }
}
