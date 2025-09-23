package com.crc.coreai.app;

import com.crc.coreai.advisor.MyLoggerAdvisor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;

import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;

import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.VectorStore;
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


    public record CodeReport(String title, List<String> suggestings) {}//用到Java21的新特性
    /**
     * 总结报告功能（使用结构化输出）
     */
    public CodeReport doChatWithReport(String message, String chatId) {
        CodeReport codeReport = chatClient.prompt()
                .system("每次对话后都要生成健身结果，标题为{用户名}的健身报告，内容为建议列表")
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(CodeReport.class);
        log.info("fitnessReport: {}", codeReport);
        return codeReport;
    }

    @Resource
    private VectorStore codeAppVectorStore;
    
    @Resource
    private Advisor queryRewriter;

    /*//RAG
    public String doChatWithRag(String message, String chatId) {
        // 查询重写
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        ChatResponse chatResponse = chatClient
                .prompt()
                // 使用改写后的查询
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                // 应用 RAG 知识库问答
                .advisors(new QuestionAnswerAdvisor(codeAppVectorStore))
                // 应用 RAG 检索增强服务（基于云知识库服务）
//                .advisors(codeAppRagCloudAdvisor)
                // 应用 RAG 检索增强服务（基于 PgVector 向量存储）
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用自定义的 RAG 检索增强服务（文档查询器 + 上下文增强器）
//                .advisors(
//                        CodeAppRagCustomAdvisorFactory.createCodeAppRagCustomAdvisor(
//                                codeAppVectorStore, "小白"
//                        )
//                )
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }
*/
}


