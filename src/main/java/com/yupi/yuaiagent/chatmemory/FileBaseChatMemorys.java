package com.yupi.yuaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileBaseChatMemorys implements ChatMemoryRepository {



    private final String BASE_DIR;


    /**
     * 创建 Kryo 对象
     * Kryo 非线程安全，因此每次读写使用独立实例
     */
    private Kryo createKryo() {
        Kryo kryo = new Kryo();
        kryo.setRegistrationRequired(false);
        kryo.setInstantiatorStrategy(
                new StdInstantiatorStrategy()
        );
        return kryo;
    }

    /**
     * 构造对象时，指定文件保存目录
     */
    public FileBaseChatMemorys(String dir) {
        this.BASE_DIR = dir;

        File baseDir = new File(dir);
        if (!baseDir.exists() && !baseDir.mkdirs()) {
            throw new IllegalStateException("创建目录失败: " + dir);
        }

        if (!baseDir.isDirectory()) {
            throw new IllegalArgumentException("不是有效的目录: " + dir);
        }
    }

    /**
     * 每个会话单独保存一个文件
     */
    private File getConversationFile(String conversationId) {
        // 防止非法会话 ID 导致路径越界
        if (conversationId == null ||
                !conversationId.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("无效的会话ID");
        }

        return new File(BASE_DIR, conversationId + ".kryo");
    }

    /**
     * 创建或获取会话消息
     */
    private List<Message> getOrCreateConversation(String conversationId) {
        File file = getConversationFile(conversationId);
        List<Message> messages = new ArrayList<>();

        if (file.exists()) {
            try (Input input =
                         new Input(new FileInputStream(file))) {

                Kryo kryo = createKryo();
                ArrayList<?> stored =
                        kryo.readObject(input, ArrayList.class);

                for (Object item : stored) {
                    messages.add((Message) item);
                }

            } catch (IOException e) {
                throw new IllegalStateException("读取会话失败", e);
            }
        }

        return messages;
    }

    /**
     * 保存会话消息
     */
    private void saveConversation(
            String conversationId,
            List<Message> messages) {

        File file = getConversationFile(conversationId);

        try (Output output =
                     new Output(new FileOutputStream(file))) {

            Kryo kryo = createKryo();

            // 统一转换成 ArrayList 后序列化
            kryo.writeObject(
                    output,
                    new ArrayList<>(messages)
            );

        } catch (IOException e) {
            throw new IllegalStateException("保存会话失败", e);
        }
    }


    /**
     * 获取所有会话 ID
     * @return
     */
    @Override
    public synchronized List<String> findConversationIds() {
        File baseDir = new File(BASE_DIR);
        File[] files = baseDir.listFiles(
                (dir,name)-> name.endsWith(".kryo")
        );
        if(files==null){
            throw new IllegalStateException("读取会话文件列表失败");
        }
        return Arrays.stream(files)
                .filter(File::isFile)
                .map(File::getName)
                .map(name->name.substring(
                        0,name.length()-5))
                .toList();
    }


    /**
     * 获取会话消息
     * @param conversationId
     * @return
     */
    @Override
    public synchronized List<Message> findByConversationId(String conversationId) {

        return getOrCreateConversation(conversationId);
    }

    /**
     * 保存完整会话消息
     * @param conversationId
     * @param messages
     */
    @Override
    public synchronized void saveAll(String conversationId, List<Message> messages) {
        saveConversation(conversationId,messages);
    }


    /**
     * 删除会话
     * @param conversationId
     */
    @Override
    public void deleteByConversationId(String conversationId) {
        File file = getConversationFile(conversationId);
        if(file.exists() && !file.delete()){
            throw new IllegalStateException("会话文件删除失败"+conversationId);
        }
    }
}
