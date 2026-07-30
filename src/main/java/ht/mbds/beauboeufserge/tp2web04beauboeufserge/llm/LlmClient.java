package ht.mbds.beauboeufserge.tp2web04beauboeufserge.llm;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.Dependent;

import java.io.Serializable;

/**
 * Classe "métier" liée au LLM utilisé (Gemini), via LangChain4j.
 */
@Dependent
public class LlmClient implements Serializable {

    private final ChatMemory chatMemory;
    private final Assistant assistant;

    public LlmClient() {
        String llmKey = System.getenv("GEMINI_KEY");
        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(llmKey)
                .modelName("gemini-flash-latest")
                .temperature(0.7)
                .build();

        this.chatMemory = MessageWindowChatMemory.withMaxMessages(10);

        this.assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .chatMemory(chatMemory)
                .build();
    }

    /**
     * Met le rôle système, à utiliser uniquement au début d'une conversation.
     * Vide la mémoire avant, car le contexte change complètement avec un nouveau rôle système.
     */
    public void setSystemRole(String role) {
        chatMemory.clear();
        chatMemory.add(SystemMessage.from(role));
    }

    /**
     * Envoie une question au LLM et retourne sa réponse.
     */
    public String chat(String question) {
        return assistant.chat(question);
    }
}