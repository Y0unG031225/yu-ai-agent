package com.yupi.yuaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileBaseChatMemory implements ChatMemory {

    private final String BASE_DIR;

    private static final Kryo kryo = new Kryo();

    static {
        kryo.setRegistrationRequired(false);
        //设置实例化策略
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
    }

    //构造对象时，指定文件保存目录
    public FileBaseChatMemory(String dir){
        this.BASE_DIR=dir;
        File baseDir= new File(dir);
        if(!baseDir.exists()){
            baseDir.mkdirs();
        }
    }


    /**
     * 每个会话文件单独保存
     * @param conversationId
     * @return
     */
    private File getConversationFile(String conversationId){
        return new File(BASE_DIR,conversationId+".kryo");
    }

    /**
     * 创建或获取会话
     * @param conversationId
     * @return
     */
    private  List<Message> getOrCreateConversation(String conversationId){
        File file = getConversationFile(conversationId);
        List<Message> messages = new ArrayList<>();
        if(file.exists()){
            try(Input input = new Input(new FileInputStream(file))){
                messages=kryo.readObject(input,ArrayList.class);
            } catch (IOException e){
                throw new IllegalStateException("读取聊天记录失败", e);
            }
        }
        return messages;
    }

    /**
     * 保存会话消息
     * @param conversationId
     * @param messages
     */
    private void saveConversation(String conversationId, List<Message> messages) {
        File file = getConversationFile(conversationId);
        try (Output output = new Output(new FileOutputStream(file))) {
            kryo.writeObject(output, messages);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }








    @Override
    public void add(String conversationId, Message message) {
        add(conversationId,List.of(message));
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        List<Message> messageList=getOrCreateConversation(conversationId);
        messageList.addAll(messages);
        saveConversation(conversationId,messageList);
    }

    @Override
    public List<Message> get(String conversationId) {
        List<Message> messageList =
                getOrCreateConversation(conversationId);
        return messageList;
    }


    /**
     * 获取n条消息
     * @param conversationId
     * @param lastN
     * @return
     */
    public List<Message> getLastN(String conversationId, int lastN) {
        List<Message> messageList =
                getOrCreateConversation(conversationId);

        return messageList.stream()
                .skip(Math.max(0, messageList.size() - lastN))
                .toList();
    }
    @Override
    public void clear(String conversationId) {
        //删除
        File file = getConversationFile(conversationId);
        if(file.exists()){
            file.delete();
        }
    }
}
