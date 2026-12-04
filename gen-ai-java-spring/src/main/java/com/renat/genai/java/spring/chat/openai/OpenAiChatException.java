package com.renat.genai.java.spring.chat.openai;

public class OpenAiChatException extends RuntimeException {

    public OpenAiChatException(String message) {
        super(message);
    }

    public OpenAiChatException(String message, Throwable cause) {
        super(message, cause);
    }


}
