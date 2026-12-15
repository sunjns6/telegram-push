package com.tutorial.telegrambot;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;

@Service
public class BotService {
    
    private final Bot bot;

    public BotService(Bot bot) {
        this.bot = bot;
    }

    public Message sendPhotoWithCaption(Long chatId, String photoPath, String caption) {
        return bot.sendPhotoWithCaption(chatId, photoPath, caption);
    }

    public void sendPhotoWithCaptionByUrl(Long chatId, String imageUrl, String caption) {
        bot.sendPhotoWithCaptionByUrl(chatId, imageUrl, caption);
    }

    public void sendPhotoWithCaptionAndFormat(Long chatId, String photoPath, String caption, String parseMode) {
        bot.sendPhotoWithCaptionAndFormat(chatId, photoPath, caption, parseMode);
    }

    public Message sendPhotoWithCaptionFromBytes(Long chatId, byte[] photoBytes, String caption) {
        return bot.sendPhotoWithCaptionFromBytes(chatId, photoBytes, caption);
    }
    
    public void sendText(Long chatId, String text) {
        bot.sendText(chatId, text);
    }
    
    public Message sendTextHtml(Long chatId, String text) {
        return bot.sendTextHtml(chatId, text);
    }
    
    public Message sendVideoWithCaption(Long chatId, String videoPath, String caption) {
        return bot.sendVideoWithCaption(chatId, videoPath, caption);
    }
    
    public void sendVideoWithCaptionByUrl(Long chatId, String videoUrl, String caption) {
        bot.sendVideoWithCaptionByUrl(chatId, videoUrl, caption);
    }
    
    public void sendVideoWithCaptionFromBytes(Long chatId, byte[] videoBytes, String caption) {
        bot.sendVideoWithCaptionFromBytes(chatId, videoBytes, caption);
    }
    
    public List<Message> sendMediaGroup(Long chatId, List<String> photoPaths, List<String> captions) {
        return bot.sendMediaGroup(chatId, photoPaths, captions);
    }
    
    public List<Message> sendMediaGroupFromBytes(Long chatId, List<byte[]> photoBytesList, List<String> captions) {
        return bot.sendMediaGroupFromBytes(chatId, photoBytesList, captions);
    }
    
    public List<Message> sendMediaGroupMixed(Long chatId, List<String> mediaPaths, String caption) {
        return bot.sendMediaGroupMixed(chatId, mediaPaths, caption);
    }
}
