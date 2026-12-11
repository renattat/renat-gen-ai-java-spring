package com.renat.genai.java.spring.chat.openai;

import com.renat.genai.java.spring.chat.openai.dto.response.SummarizationResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/openai/chat")
public class OpenAiChatController {

    private final static String SYSTEM_PROMPT = "You are a helpful assistant that summarize any given content. " +
            "Ensure the summary is concise, informative, and captures the key points. " +
            "Use a friendly and approachable tone while maintaining professionalism." +
            "Do not answer anything other than the summarization. If the question is not about summarization, " +
            "response with 'I can only help with summarization tasks.'";

    private final static String SYSTEM_PROMPT_CODE = "You are a senior engineer. Generate code based on the given description. " +
            "Ensure the code is idiomatic, efficient, and follows best practices.";


    private final ChatClient chatClient;
    private final OpenAiService openAiService;

    public OpenAiChatController(@Qualifier("openAIChatClient") ChatClient chatClient, OpenAiService openAiService) {
        this.chatClient = chatClient;
        this.openAiService = openAiService;
    }

    @PostMapping("/summarize")
    public ChatClientResponse summarize(@RequestBody String message) {
        return chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT)
                .call()
                .chatClientResponse();
    }

    @PostMapping(value = "/summarize-with-streaming", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> summarizeWithStreaming(@RequestBody String message) {
        return chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT)
                .stream()
                .content()
                .bufferTimeout(5, Duration.ofMillis(200))
                .map(tokenList -> String.join(",", tokenList));
    }

    @PostMapping("/summarize-with-openai-java-client")
    public String summarizeWithOpenAIJavaClient(@RequestBody String message) {
        return openAiService.chat(message);
    }

    @PostMapping("/summarize-meeting-notes")
    public String summarizeMeetingNotes(@RequestBody String meetingNotes) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(u -> u.text("Can you summarize the following meeting notes: {meetingNotes}" +
                                " Use the format as described in the following example while doing the summarization:" +
                                " Input: In today’s sales strategy meeting, we reviewed Q3 targets and performance gaps. The team agreed to focus on enterprise clients and strengthen partnerships." +
                                " A proposal was made to expand into two new regions. Marketing suggested aligning campaigns with sales objectives to improve lead conversion and shorten sales cycles." +
                                " Output:" +
                                " Action Items:" +
                                "* Focus on enterprise clients and partnerships." +
                                "* Explore expansion into two new regions." +
                                "* Align marketing campaigns with sales objectives." +
                                " Decisions:" +
                                "* Enterprise clients prioritized for Q3." +
                                "* Marketing and sales to work jointly on lead conversion.")
                        .param("meetingNotes", meetingNotes))
                .call()
                .content();

    }

    @PostMapping("/summarize-meeting-notes-structured")
    public SummarizationResponse summarizeMeetingNotesStructuredOutput(@RequestBody String meetingNotes) {
        try {
            return chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(u -> u.text("Can you summarize the following meeting notes: {meetingNotes}" +
                                    " Use the format as described in the following example while doing the summarization:" +
                                    " Input: In today’s sales strategy meeting, we reviewed Q3 targets and performance gaps. The team agreed to focus on enterprise clients and strengthen partnerships." +
                                    " A proposal was made to expand into two new regions. Marketing suggested aligning campaigns with sales objectives to improve lead conversion and shorten sales cycles." +
                                    " Output:" +
                                    " Action Items:" +
                                    "* Focus on enterprise clients and partnerships." +
                                    "* Explore expansion into two new regions." +
                                    "* Align marketing campaigns with sales objectives." +
                                    " Decisions:" +
                                    "* Enterprise clients prioritized for Q3." +
                                    "* Marketing and sales to work jointly on lead conversion.")
                            .param("meetingNotes", meetingNotes))
                    .call()
                    .entity(SummarizationResponse.class);
        } catch (Exception e) {
            return new SummarizationResponse(null, null, e.getMessage());
        }
    }

    @PostMapping("/summarize-meeting-notes-structured-list")
    public List<SummarizationResponse> summarizeMeetingNotesStructuredOutputList(@RequestBody String meetingNotes) {
        try {
            return chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(u -> u.text("Can you summarize the following meeting notes: {meetingNotes}" +
                                    " Use the format as described in the following example while doing the summarization:" +
                                    " Input: In today’s sales strategy meeting, we reviewed Q3 targets and performance gaps. The team agreed to focus on enterprise clients and strengthen partnerships." +
                                    " A proposal was made to expand into two new regions. Marketing suggested aligning campaigns with sales objectives to improve lead conversion and shorten sales cycles." +
                                    " Output:" +
                                    " Action Items:" +
                                    "* Focus on enterprise clients and partnerships." +
                                    "* Explore expansion into two new regions." +
                                    "* Align marketing campaigns with sales objectives." +
                                    " Decisions:" +
                                    "* Enterprise clients prioritized for Q3." +
                                    "* Marketing and sales to work jointly on lead conversion.")
                            .param("meetingNotes", meetingNotes))
                    .call()
                    .entity(new ParameterizedTypeReference<List<SummarizationResponse>>() {});

        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @PostMapping("/generate-code")
    public String generateCode(@RequestBody String message) {
        return chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT_CODE)
                .call()
                .content();
    }

    @PostMapping("/test")
    public String test(@RequestBody String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @PostMapping("/general-chat")
    public String generateChat(@RequestBody String message) {
        var chatOptions = ChatOptions.builder()
                .maxTokens(200)
                .temperature(0.2)
                .topP(0.8)
                .stopSequences(List.of("END_OF_PARAGRAPH"));

        return chatClient.prompt()
                .user(message)
                .options(chatOptions)
                .call()
                .content();
    }
}
