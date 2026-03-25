package com.dada.daaiagent.saver;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.checkpoint.Checkpoint;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import java.util.LinkedList;
public class MyMemorySaver extends MemorySaver {
    private final int maxCheckpointsPerThread;
    public MyMemorySaver(int maxCheckpointsPerThread) {
        this.maxCheckpointsPerThread = maxCheckpointsPerThread;
    }
    @Override
    protected void insertedCheckpoint(RunnableConfig config, LinkedList<Checkpoint> checkpoints, Checkpoint checkpoint) throws Exception {
        while (checkpoints.size() > maxCheckpointsPerThread) {
            checkpoints.removeLast();
        }
    }
}