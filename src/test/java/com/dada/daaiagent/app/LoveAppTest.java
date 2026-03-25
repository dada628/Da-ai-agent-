package com.dada.daaiagent.app;

import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class LoveAppTest {

    @Resource
    LoveApp loveApp;
    @Test
    void dochat() throws GraphRunnerException {
        String chatid= UUID.randomUUID().toString();

        String message="你好，我叫哒哒";
        String response = loveApp.dochatreprot(message, chatid);

       message="我想要恋爱，该怎么办";
        response = loveApp.dochatreprot(message, chatid);

       message="我刚刚跟你说了什么";
        response = loveApp.dochatreprot(message, chatid);
    }
}