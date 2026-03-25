package com.dada.daaiagent.app;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.dada.daaiagent.interceptor.GuardrailInterceptor;
import com.dada.daaiagent.interceptor.LoggingInterceptor;
import com.dada.daaiagent.interceptor.ToolMonitoringInterceptor;
import com.dada.daaiagent.saver.MyMemorySaver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class LoveApp {
    //构造器注入
    private ReactAgent agent;
    private ReactAgent reportagent;

    //格式化指令
    String customSchema = """
    请按照每次对话后都要生成恋爱报告，标题为{用户名}的恋爱报告，内容为建议列表
    """;


    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";
    //初始化AI恋爱大师智能体
    public LoveApp(ChatModel dashscopeChatModel) {
        //创建智能体
        agent = ReactAgent.builder()
                .name("LoveTeacher_agent")
                .model(dashscopeChatModel)
                .interceptors(new GuardrailInterceptor(), new LoggingInterceptor(), new ToolMonitoringInterceptor())
                .systemPrompt(SYSTEM_PROMPT)
                .saver(new MyMemorySaver(10))
                .build();
        //创建报告智能体
        reportagent = ReactAgent.builder()
                .name("schema_agent")
                .model(dashscopeChatModel)
                .systemPrompt(SYSTEM_PROMPT)
                .interceptors(new GuardrailInterceptor(), new LoggingInterceptor(), new ToolMonitoringInterceptor())
                .saver(new MyMemorySaver(10))
                .outputSchema(customSchema)
                .build();

    }
    //ai基础对话（支持多轮对话）
    public String dochat(String message, String userId) throws GraphRunnerException {
        log.info("chat request userId={},  message={}", userId, message);
        RunnableConfig runnableConfig = RunnableConfig.builder().threadId(userId).build();
        AssistantMessage response = agent.call( message, runnableConfig);
        log.info("response:{}", response.getText());
       return  response.getText();
    }

    //ai恋爱报告
    public String dochatreprot(String message, String userId) throws GraphRunnerException {
        log.info("chat request userId={},  message={}", userId, message);
        RunnableConfig runnableConfig = RunnableConfig.builder().threadId(userId).build();
        AssistantMessage response = reportagent.call( message, runnableConfig);
        log.info("response:{}", response.getText());
        return  response.getText();
    }

}
