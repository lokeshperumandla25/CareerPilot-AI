package com.manoj.resumebuilder.service.impl;

import com.manoj.resumebuilder.exception.AIProviderException;
import com.manoj.resumebuilder.service.AIService;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.core.functions.CheckedSupplier;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;

import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AIServiceImpl implements AIService {

    private static final Logger log =
            LoggerFactory.getLogger(AIServiceImpl.class);

    private final ChatClient chatClient;

    private final CircuitBreaker circuitBreaker;

    private final Retry retry;

    private final TimeLimiter timeLimiter;

    private final ExecutorService executorService =
            Executors.newVirtualThreadPerTaskExecutor();

    public AIServiceImpl(
            ChatClient.Builder builder,
            CircuitBreakerRegistry circuitBreakerRegistry,
            RetryRegistry retryRegistry,
            TimeLimiterRegistry timeLimiterRegistry) {

        this.chatClient = builder.build();

        this.circuitBreaker =
                circuitBreakerRegistry.circuitBreaker("groqAi");

        this.retry =
                retryRegistry.retry("groqAi");

        this.timeLimiter =
                timeLimiterRegistry.timeLimiter("groqAi");
    }

    @Override
    public String generateResume(String prompt) {

        return executePrompt(prompt);
    }

    @Override
    public String generateCoverLetter(String prompt) {

        return executePrompt(prompt);
    }

    @Override
    public String improveResume(String resumeText) {

        String prompt = """
                You are a Senior Resume Writer and ATS Optimization Specialist.

                Improve the following resume.

                Rules:
                - Preserve all factual information.
                - Do not invent companies, jobs, degrees, dates, skills,
                  achievements, or technologies.
                - Improve grammar and professional wording.
                - Make bullet points concise and achievement-oriented.
                - Improve ATS keyword relevance where appropriate.
                - Keep the structure clean.
                - Return ONLY Markdown.
                - Do not use a code block.
                - Do not add explanations.

                Resume:

                %s
                """.formatted(resumeText);

        return executePrompt(prompt);
    }

    @Override
    public String calculateATSScore(String resumeText) {

        String prompt = """
                You are an expert ATS Resume Analyzer.

                Analyze the following resume for ATS compatibility.

                Return ONLY Markdown using this structure:

                # ATS RESUME ANALYSIS

                ## ATS SCORE

                Give a score from 0 to 100.

                ## STRENGTHS

                - Strength
                - Strength

                ## MISSING SKILLS

                - Missing skill
                - Missing skill

                ## WEAK POINTS

                - Weak point
                - Weak point

                ## IMPROVEMENT SUGGESTIONS

                - Suggestion
                - Suggestion

                ## KEYWORD RECOMMENDATIONS

                - Keyword
                - Keyword

                Do not invent information about the candidate.
                Analyze only the supplied resume.

                Resume:

                %s
                """.formatted(resumeText);

        return executePrompt(prompt);
    }

    private String executePrompt(String prompt) {

        if (prompt == null || prompt.isBlank()) {

            throw new IllegalArgumentException(
                    "AI prompt cannot be empty"
            );
        }

        log.info("Sending AI request");

        CheckedSupplier<String> supplier =
                CircuitBreaker.decorateCheckedSupplier(
                        circuitBreaker,
                        Retry.decorateCheckedSupplier(
                                retry,
                                () -> chatClient
                                        .prompt(prompt)
                                        .call()
                                        .content()
                        )
                );

        try {

            return timeLimiter.executeFutureSupplier(
                    () ->
                            CompletableFuture.supplyAsync(
                                    () -> {

                                        try {

                                            String result =
                                                    supplier.get();

                                            if (result == null
                                                    || result.isBlank()) {

                                                throw new AIProviderException(
                                                        "AI provider returned empty content"
                                                );
                                            }

                                            return result;

                                        } catch (AIProviderException ex) {

                                            throw ex;

                                        } catch (Throwable ex) {

                                            log.error(
                                                    "Groq API failed inside supplier",
                                                    ex
                                            );

                                            throw new AIProviderException(
                                                    "AI provider request failed",
                                                    ex
                                            );
                                        }
                                    },
                                    executorService
                            )
            );

        } catch (Exception ex) {

            log.error(
                    "Groq API failed while executing request",
                    ex
            );

            throw new AIProviderException(
                    "AI provider request failed",
                    ex
            );
        }
    }

    @PreDestroy
    public void shutdownExecutor() {

        log.info("Shutting down AI executor");

        executorService.shutdown();
    }
}