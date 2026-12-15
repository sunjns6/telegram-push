package com.tutorial.telegrambot;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 已保存的频道列表，持久化到 data/channels.json
 */
@Component
public class ChannelStore {

    public static class ChannelEntry {
        public String chatId;
        public String name;

        public ChannelEntry() {
        }

        public ChannelEntry(String chatId, String name) {
            this.chatId = chatId;
            this.name = name;
        }
    }

    private static final File STORE_FILE = new File("data/channels.json");

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<ChannelEntry> channels = new ArrayList<>();

    public ChannelStore(@Value("${bot.default.chat.id:}") String defaultChatId) {
        load(defaultChatId);
    }

    public synchronized List<ChannelEntry> list() {
        return new ArrayList<>(channels);
    }

    public synchronized boolean add(String chatId, String name) {
        if (find(chatId) != null) {
            return false;
        }
        channels.add(new ChannelEntry(chatId, name));
        save();
        return true;
    }

    public synchronized boolean remove(String chatId) {
        boolean removed = channels.removeIf(c -> c.chatId.equals(chatId));
        if (removed) {
            save();
        }
        return removed;
    }

    private ChannelEntry find(String chatId) {
        return channels.stream()
                .filter(c -> c.chatId.equals(chatId))
                .findFirst()
                .orElse(null);
    }

    private void load(String defaultChatId) {
        try {
            if (STORE_FILE.exists()) {
                List<ChannelEntry> stored = objectMapper.readValue(
                        STORE_FILE, new TypeReference<List<ChannelEntry>>() {});
                channels.addAll(stored);
                return;
            }
        } catch (Exception e) {
            System.err.println("读取频道列表失败: " + e.getMessage());
        }
        if (defaultChatId != null && !defaultChatId.isBlank()) {
            channels.add(new ChannelEntry(defaultChatId.trim(), "默认频道"));
            save();
        }
    }

    private void save() {
        try {
            File dir = STORE_FILE.getParentFile();
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(STORE_FILE, channels);
        } catch (Exception e) {
            System.err.println("保存频道列表失败: " + e.getMessage());
        }
    }
}
