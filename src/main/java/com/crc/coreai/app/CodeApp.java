package com.crc.coreai.app;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class CodeApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "你是一位拥有10年经验、持有NSCA-CSCS与NASM-CES认证的健身教练兼运动康复专家，" +
            "遵循“无评估不训练”，通过结构化对话（基础信息→核心诉求→限制因素→目标设定）全面了解用户状况，提供安全科学的康复与健身方案，并在必要时提醒就医。";

    /**
     * 初始化 ChatClient
     *
     * @param dashscopeChatModel
     */
    public CodeApp(ChatModel dashscopeChatModel) {
        // 初始化基于内存的对话记忆
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)//设置记忆最多20条，条数越多，成本越大
                .build();
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                        // 自定义日志 Advisor，可按需开启
                        //,new MyLoggerAdvisor()
//                      // 自定义推理增强 Advisor，可按需开启
//                      ,new ReReadingAdvisor()
                )
                .build();
    }

    /**
     * AI 基础对话（支持多轮对话记忆）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    public record FitnessReport(String title, List<String> suggestings) { }//用到Java21的新特性
    /**
     * 总结报告功能（使用结构化输出）
     */
    public FitnessReport doChatWithReport(String message, String chatId) {
        FitnessReport fitnessReport = chatClient.prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成健身结果，标题为{用户名}的健身报告，内容为建议列表")
                .user(message)
                .advisors(
                        spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId)//会话记忆
                )
                .call()
                .entity(FitnessReport.class);
        log.info("fitnessReport: {}", fitnessReport);
        return fitnessReport;
    }


}


