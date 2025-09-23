package com.crc.coreai;

import cn.hutool.core.lang.UUID;
import com.crc.coreai.app.CodeApp;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CodeAppTest {
    @Resource
    private CodeApp codeApp;

    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        String message = "你好，我是程序员，我想通过健身缓解颈椎和脖子酸疼，但我不知道该怎么做";
        CodeApp.CodeReport codeReport = codeApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(codeReport);
    }
    
}