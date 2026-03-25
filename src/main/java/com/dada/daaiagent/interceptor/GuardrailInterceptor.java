package com.dada.daaiagent.interceptor;

import com.alibaba.cloud.ai.graph.agent.interceptor.ModelCallHandler;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelInterceptor;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelRequest;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelResponse;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * 在调用大模型前为当前请求中每一条消息的文本加上统一前缀（例如引导逐条再读）。
 */
public class GuardrailInterceptor extends ModelInterceptor {

    private static final String REREAD_PREFIX = "再次阅读这个问题：";

    @Override
    public ModelResponse interceptModel(ModelRequest request, ModelCallHandler handler) {
        List<Message> original = request.getMessages();
        if (original == null || original.isEmpty()) {
            return handler.call(request);
        }

        List<Message> messages = new ArrayList<>(original);
        for (int i = 0; i < messages.size(); i++) {
            Message msg = messages.get(i);
            String body = msg.getText() != null ? msg.getText() : "";
            String newText = REREAD_PREFIX + body;
            messages.set(i, copyMessageWithNewText(msg, newText));
        }

        ModelRequest modified = ModelRequest.builder(request)
                .messages(messages)
                .build();
        return handler.call(modified);
    }

    private static Message copyMessageWithNewText(Message msg, String newText) {
        if (msg instanceof UserMessage) {
            return new UserMessage(newText);
        }
        if (msg instanceof AssistantMessage) {
            return new AssistantMessage(newText);
        }
        if (msg instanceof SystemMessage) {
            return new SystemMessage(newText);
        }
        return new UserMessage(newText);
    }

    @Override
    public String getName() {
        return "GuardrailInterceptor";
    }
}
