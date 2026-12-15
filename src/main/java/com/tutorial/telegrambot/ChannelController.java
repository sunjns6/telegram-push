package com.tutorial.telegrambot;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.objects.Chat;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberAdministrator;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberBanned;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberLeft;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberMember;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberOwner;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberRestricted;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/channels")
public class ChannelController {

    private final ChannelStore channelStore;
    private final Bot bot;

    public ChannelController(ChannelStore channelStore, Bot bot) {
        this.channelStore = channelStore;
        this.bot = bot;
    }

    @GetMapping
    public List<Map<String, Object>> listChannels() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (ChannelStore.ChannelEntry entry : channelStore.list()) {
            result.add(buildChannelInfo(entry));
        }
        return result;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addChannel(@RequestBody Map<String, String> body) {
        String chatId = body.getOrDefault("chatId", "").trim();
        String name = body.getOrDefault("name", "").trim();
        if (chatId.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "请填写聊天ID"));
        }
        if (!chatId.matches("-?\\d+") && !chatId.startsWith("@")) {
            return ResponseEntity.badRequest().body(Map.of("success", false,
                    "message", "聊天ID格式不正确：应为数字ID（如 -1001234567890）或 @频道用户名"));
        }

        Chat chat;
        try {
            chat = bot.getChatInfo(chatId);
        } catch (TelegramApiException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false,
                    "message", "无法访问该会话，请确认机器人已加入且为管理员：" + e.getMessage()));
        }

        // 统一存数字ID，@用户名解析后也转为数字ID，保证发送接口兼容
        String resolvedChatId = String.valueOf(chat.getId());
        if (name.isEmpty()) {
            name = chat.getTitle() != null ? chat.getTitle()
                    : chat.getUserName() != null ? chat.getUserName() : resolvedChatId;
        }
        if (!channelStore.add(resolvedChatId, name)) {
            return ResponseEntity.status(409).body(Map.of("success", false, "message", "该频道已在列表中"));
        }
        return ResponseEntity.ok(Map.of("success", true, "message", "添加成功",
                "chatId", resolvedChatId, "name", name));
    }

    @DeleteMapping("/{chatId}")
    public ResponseEntity<Map<String, Object>> deleteChannel(@PathVariable String chatId) {
        if (!channelStore.remove(chatId)) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "频道不存在"));
        }
        return ResponseEntity.ok(Map.of("success", true, "message", "已删除"));
    }

    private Map<String, Object> buildChannelInfo(ChannelStore.ChannelEntry entry) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("chatId", entry.chatId);
        info.put("name", entry.name);
        List<String> errors = new ArrayList<>();

        try {
            Chat chat = bot.getChatInfo(entry.chatId);
            info.put("title", chat.getTitle() != null ? chat.getTitle() : chat.getUserName());
            info.put("type", chat.getType());
        } catch (TelegramApiException e) {
            errors.add("频道信息获取失败：" + e.getMessage());
        }

        try {
            info.put("memberCount", bot.getChatMemberCount(entry.chatId));
        } catch (TelegramApiException e) {
            errors.add("成员数获取失败（机器人需要是管理员）");
        }

        try {
            ChatMember member = bot.getChatMember(entry.chatId, bot.getBotUserId());
            applyBotMemberInfo(info, member);
        } catch (TelegramApiException e) {
            info.put("botStatus", "not_member");
            info.put("canPostMessages", false);
            errors.add("机器人不在该会话中");
        }

        info.put("error", errors.isEmpty() ? null : String.join("；", errors));
        return info;
    }

    private void applyBotMemberInfo(Map<String, Object> info, ChatMember member) {
        if (member instanceof ChatMemberOwner) {
            info.put("botStatus", "creator");
            info.put("canPostMessages", true);
        } else if (member instanceof ChatMemberAdministrator admin) {
            info.put("botStatus", "administrator");
            // 频道里该字段表示能否发帖；群组里为 null，默认可以发消息
            info.put("canPostMessages", admin.getCanPostMessages() == null || admin.getCanPostMessages());
        } else if (member instanceof ChatMemberMember) {
            info.put("botStatus", "member");
            info.put("canPostMessages", false);
        } else if (member instanceof ChatMemberRestricted) {
            info.put("botStatus", "restricted");
            info.put("canPostMessages", false);
        } else if (member instanceof ChatMemberLeft) {
            info.put("botStatus", "left");
            info.put("canPostMessages", false);
        } else if (member instanceof ChatMemberBanned) {
            info.put("botStatus", "kicked");
            info.put("canPostMessages", false);
        } else {
            info.put("botStatus", member.getStatus());
            info.put("canPostMessages", false);
        }
    }
}
