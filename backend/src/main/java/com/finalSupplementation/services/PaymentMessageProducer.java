package com.finalSupplementation.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finalSupplementation.utils.dto.PaymentMessage;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SqsException;

@Service
public class PaymentMessageProducer {

    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private final SqsClient sqsClient;
    private final String queueUrl;
    private final Timer publishTimer;
    private final Counter publishSuccessCounter;
    private final Counter publishFailureCounter;

    public PaymentMessageProducer(SqsClient sqsClient,
                                  @Value("${aws.sqs.queue-url}") String queueUrl,
                                  MeterRegistry meterRegistry) {
        this.sqsClient = sqsClient;
        this.queueUrl = queueUrl;
        this.publishTimer = Timer.builder("sqs.publish")
                .description("Latency of publishing payment messages to SQS")
                .tag("queue", "payment-process-sqs")
                .publishPercentileHistogram()
                .register(meterRegistry);
        this.publishSuccessCounter = Counter.builder("sqs.publish.result")
                .description("Count of SQS publish outcomes")
                .tag("queue", "payment-process-sqs")
                .tag("outcome", "success")
                .register(meterRegistry);
        this.publishFailureCounter = Counter.builder("sqs.publish.result")
                .description("Count of SQS publish outcomes")
                .tag("queue", "payment-process-sqs")
                .tag("outcome", "failure")
                .register(meterRegistry);
    }

    public void publish(PaymentMessage message) {
        Timer.Sample sample = Timer.start();
        try {
            String body = objectMapper.writeValueAsString(message);
            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(body)
                    .messageGroupId(message.cartId().toString())
                    .build());
            publishSuccessCounter.increment();
        } catch (JsonProcessingException e) {
            publishFailureCounter.increment();
            throw new RuntimeException("Failed to serialize PaymentMessage", e);
        } catch (SqsException e) {
            publishFailureCounter.increment();
            throw new RuntimeException("Failed to send message to SQS queue", e);
        } finally {
            sample.stop(publishTimer);
        }
    }
}
