package com.x.web.api.MyOptimumInterView.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class MyOptimumWebSocketHandler implements WebSocketHandler {
    private final Sinks.Many<String> broadcastSink = Sinks.many()
            .multicast()
            .onBackpressureBuffer(100);

    private final ConcurrentHashMap<String, WebSocketSession> activeSessions = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        String sessionId = session.getId();
        activeSessions.put(sessionId, session);

        Mono<Void> input = session.receive()
                .map(webSocketMessage -> webSocketMessage.getPayloadAsText())
                .doOnNext(message -> {
                    String broadcastMsg = "Optimum User[" + sessionId + "]：" + message;
                    broadcastSink.tryEmitNext(broadcastMsg);
                })
                .doOnError(e -> log.error("receive error:{} " , e.getMessage()))
                .then();

        Flux<String> broadcastFlux = broadcastSink.asFlux()
                .doOnCancel(() -> log.info("onCancel"));

        Mono<Void> output = session.send(
                broadcastFlux.map(session::textMessage)
        );

        return Mono.zip(input, output)
                .doFinally(signalType -> {
                    activeSessions.remove(sessionId);
                    System.out.println("Connection closed: " + sessionId + "，type: " + signalType);
                    broadcastSink.tryEmitNext("Optimum User[" + sessionId + "] disconnected..");
                })
                .then();
    }
}
