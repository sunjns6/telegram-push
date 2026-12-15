package com.tutorial.telegrambot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.CopyMessage;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChat;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatMember;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatMemberCount;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendVideo;
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup;
import org.telegram.telegrambots.meta.api.objects.Chat;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description
 * @Author SUNJJ
 * @Date 2025/9/18
 **/
@Component
public class Bot extends TelegramLongPollingBot {

    @Value("${bot.username}")
    private String botUsername;

    @Value("${bot.token}")
    private String botToken;

    @Value("${bot.default.chat.id}")
    private String defaultChatId;

    /**
     * 通过构造器注入代理配置：访问 api.telegram.org 需要代理时在 application.properties 中配置
     */
    public Bot(
            @Value("${bot.proxy.type:NO_PROXY}") String proxyType,
            @Value("${bot.proxy.host:}") String proxyHost,
            @Value("${bot.proxy.port:0}") int proxyPort) {
        super(buildOptions(proxyType, proxyHost, proxyPort));
    }

    private static DefaultBotOptions buildOptions(String proxyType, String proxyHost, int proxyPort) {
        DefaultBotOptions options = new DefaultBotOptions();
        if (proxyType != null && !proxyType.isBlank() && !"NO_PROXY".equalsIgnoreCase(proxyType.trim())) {
            options.setProxyType(DefaultBotOptions.ProxyType.valueOf(proxyType.trim().toUpperCase()));
            options.setProxyHost(proxyHost);
            options.setProxyPort(proxyPort);
        }
        return options;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }


    @Override
    public void onUpdateReceived(Update update) {
        // 安全检查更新对象是否包含消息
        if (update != null && update.hasMessage()) {
            var msg = update.getMessage();
            // 进一步检查消息对象及其关键属性是否为空
            if (msg != null && msg.getFrom() != null && msg.getText() != null) {
                var user = msg.getFrom();
                var id = user.getId();

                sendText(Long.valueOf(defaultChatId),"外语学院,新院长-樊院长,欢迎您的加入!");

                System.out.println(user.getFirstName() + " wrote " + msg.getText());
            }
        }
    }


    public void sendText(Long who, String what){
        SendMessage sm = SendMessage.builder()
                .chatId(who.toString()) //Who are we sending a message to
                .text(what).build();    //Message content
        try {
            execute(sm);                        //Actually sending the message
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);      //Any error will be printed here
        }
    }

    /**
     * 发送HTML格式的文本消息
     */
    public Message sendTextHtml(Long who, String what){
        SendMessage sm = SendMessage.builder()
                .chatId(who.toString())
                .text(what)
                .parseMode("HTML")
                .build();
        try {
            return execute(sm);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 发送本地图片和文字
     *
     * @param chatId  接收者聊天ID
     * @param photoPath 图片路径
     * @param caption 图片说明文字
     */
    public Message sendPhotoWithCaption(Long chatId, String photoPath, String caption) {
        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(chatId.toString());
        
        // 检查是否为网络URL，如果是则使用InputFile包装URL，否则作为本地文件处理
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            // 网络URL，使用InputFile包装
            sendPhoto.setPhoto(new InputFile(photoPath));
        } else {
            // 本地文件路径，使用InputFile包装
            sendPhoto.setPhoto(new InputFile(new File(photoPath), new File(photoPath).getName()));
        }
        
        if (caption != null && !caption.isEmpty()) {
            sendPhoto.setCaption(caption);
            sendPhoto.setParseMode("HTML");
        }
        
        try {
            return execute(sendPhoto);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送网络图片和文字
     *
     * @param chatId  接收者聊天ID
     * @param imageUrl 图片URL
     * @param caption 图片说明文字
     */
    public void sendPhotoWithCaptionByUrl(Long chatId, String imageUrl, String caption) {
        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(chatId.toString());
        // 根据Telegram Bot API要求，即使是URL也需要使用InputFile包装
        sendPhoto.setPhoto(new InputFile(imageUrl));
        if (caption != null && !caption.isEmpty()) {
            sendPhoto.setCaption(caption);
            sendPhoto.setParseMode("HTML");
        }
        
        try {
            execute(sendPhoto);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送图片和文字（可设置更多选项）
     *
     * @param chatId  接收者聊天ID
     * @param photoPath 图片路径
     * @param caption 图片说明文字
     * @param parseMode 解析模式，如 "HTML" 或 "Markdown"
     */
    public void sendPhotoWithCaptionAndFormat(Long chatId, String photoPath, String caption, String parseMode) {
        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(chatId.toString());
        
        // 检查是否为网络URL，如果是则使用InputFile包装URL，否则作为本地文件处理
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            // 网络URL，使用InputFile包装
            sendPhoto.setPhoto(new InputFile(photoPath));
        } else {
            // 本地文件路径，使用InputFile包装
            sendPhoto.setPhoto(new InputFile(new File(photoPath), new File(photoPath).getName()));
        }
        
        sendPhoto.setCaption(caption);
        if (parseMode != null && !parseMode.isEmpty()) {
            sendPhoto.setParseMode(parseMode);
        }
        
        try {
            execute(sendPhoto);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送字节数组图片和文字
     *
     * @param chatId  接收者聊天ID
     * @param photoBytes 图片字节数组
     * @param caption 图片说明文字
     */
    public Message sendPhotoWithCaptionFromBytes(Long chatId, byte[] photoBytes, String caption) {
        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(chatId.toString());
        
        // 创建临时文件来发送图片
        try {
            File tempFile = File.createTempFile("temp_photo_", ".jpg");
            tempFile.deleteOnExit();
            
            // 写入字节数组到临时文件
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(photoBytes);
            }
            
            sendPhoto.setPhoto(new InputFile(tempFile, tempFile.getName()));
            if (caption != null && !caption.isEmpty()) {
                sendPhoto.setCaption(caption);
                sendPhoto.setParseMode("HTML");
            }
            
            return execute(sendPhoto);
        } catch (TelegramApiException | java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送媒体组（多张图片），整体作为一条相册消息，说明文字显示在相册下方
     *
     * @param chatId  接收者聊天ID
     * @param photoPaths 图片路径/URL列表
     * @param captions 图片说明文字列表（仅第一个生效，Telegram相册共用一条说明）
     */
    public List<Message> sendMediaGroup(Long chatId, List<String> photoPaths, List<String> captions) {
        SendMediaGroup sendMediaGroup = new SendMediaGroup();
        sendMediaGroup.setChatId(chatId.toString());
        
        String caption = (captions != null && !captions.isEmpty()) ? captions.get(0) : null;
        List<InputMedia> mediaList = new ArrayList<>();
        
        for (int i = 0; i < photoPaths.size(); i++) {
            mediaList.add(buildPhotoMedia(photoPaths.get(i), i == 0 ? caption : null));
        }
        
        sendMediaGroup.setMedias(mediaList);
        
        try {
            return execute(sendMediaGroup);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送媒体组（多张图片）- 使用字节数组
     *
     * @param chatId  接收者聊天ID
     * @param photoBytesList 图片字节数组列表
     * @param captions 图片说明文字列表（仅第一个生效）
     */
    public List<Message> sendMediaGroupFromBytes(Long chatId, List<byte[]> photoBytesList, List<String> captions) {
        SendMediaGroup sendMediaGroup = new SendMediaGroup();
        sendMediaGroup.setChatId(chatId.toString());
        
        String caption = (captions != null && !captions.isEmpty()) ? captions.get(0) : null;
        List<InputMedia> mediaList = new ArrayList<>();
        
        try {
            for (int i = 0; i < photoBytesList.size(); i++) {
                File tempFile = File.createTempFile("temp_photo_", ".jpg");
                tempFile.deleteOnExit();
                
                try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                    fos.write(photoBytesList.get(i));
                }
                
                mediaList.add(buildPhotoMedia(tempFile.getAbsolutePath(), i == 0 ? caption : null));
            }
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
        
        sendMediaGroup.setMedias(mediaList);
        
        try {
            return execute(sendMediaGroup);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送相册（图片/视频混合），整体作为一条消息，说明文字挂在第一项上
     *
     * @param chatId  接收者聊天ID
     * @param mediaPaths 媒体路径/URL列表（按扩展名区分图片和视频）
     * @param caption 相册说明文字
     */
    public List<Message> sendMediaGroupMixed(Long chatId, List<String> mediaPaths, String caption) {
        SendMediaGroup sendMediaGroup = new SendMediaGroup();
        sendMediaGroup.setChatId(chatId.toString());
        
        List<InputMedia> mediaList = new ArrayList<>();
        for (int i = 0; i < mediaPaths.size(); i++) {
            String mediaPath = mediaPaths.get(i);
            String itemCaption = i == 0 ? caption : null;
            mediaList.add(isVideoPath(mediaPath)
                    ? buildVideoMedia(mediaPath, itemCaption)
                    : buildPhotoMedia(mediaPath, itemCaption));
        }
        
        sendMediaGroup.setMedias(mediaList);
        
        try {
            return execute(sendMediaGroup);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    public static boolean isVideoPath(String path) {
        String lower = path.toLowerCase();
        return lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".m4v")
                || lower.endsWith(".webm") || lower.endsWith(".avi") || lower.endsWith(".mkv");
    }
    
    /**
     * 构建输入媒体：URL直接引用；本地文件通过attach://方式上传
     */
    private InputMediaPhoto buildPhotoMedia(String pathOrUrl, String caption) {
        InputMediaPhoto media;
        if (pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")) {
            media = new InputMediaPhoto(pathOrUrl);
        } else {
            File file = new File(pathOrUrl);
            String attachName = file.getName();
            media = new InputMediaPhoto("attach://" + attachName);
            media.setNewMedia(true);
            media.setMediaName(attachName);
            media.setNewMediaFile(file);
        }
        applyCaption(media, caption);
        return media;
    }
    
    /**
     * 构建输入视频：URL直接引用；本地文件通过attach://方式上传
     */
    private InputMediaVideo buildVideoMedia(String pathOrUrl, String caption) {
        InputMediaVideo media;
        if (pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")) {
            media = new InputMediaVideo(pathOrUrl);
        } else {
            File file = new File(pathOrUrl);
            String attachName = file.getName();
            media = new InputMediaVideo("attach://" + attachName);
            media.setNewMedia(true);
            media.setMediaName(attachName);
            media.setNewMediaFile(file);
        }
        media.setSupportsStreaming(true);
        applyCaption(media, caption);
        return media;
    }
    
    private void applyCaption(InputMedia media, String caption) {
        if (caption != null && !caption.isEmpty()) {
            media.setCaption(caption);
            media.setParseMode("HTML");
        }
    }


    public void copyMessage(Long who, Integer msgId){
        CopyMessage cm = CopyMessage.builder()
                .fromChatId(who.toString())  //We copy from the user
                .chatId(who.toString())      //And send it back to him
                .messageId(msgId)            //Specifying what message
                .build();
        try {
            execute(cm);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送本地视频和文字
     *
     * @param chatId  接收者聊天ID
     * @param videoPath 视频路径
     * @param caption 视频说明文字
     */
    public Message sendVideoWithCaption(Long chatId, String videoPath, String caption) {
        SendVideo sendVideo = new SendVideo();
        sendVideo.setChatId(chatId.toString());
        
        // 检查是否为网络URL，如果是则使用InputFile包装URL，否则作为本地文件处理
        if (videoPath.startsWith("http://") || videoPath.startsWith("https://")) {
            // 网络URL，使用InputFile包装
            sendVideo.setVideo(new InputFile(videoPath));
        } else {
            // 本地文件路径，使用InputFile包装
            sendVideo.setVideo(new InputFile(new File(videoPath), new File(videoPath).getName()));
        }
        
        if (caption != null && !caption.isEmpty()) {
            sendVideo.setCaption(caption);
            sendVideo.setParseMode("HTML");
        }
        
        try {
            return execute(sendVideo);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送网络视频和文字
     *
     * @param chatId  接收者聊天ID
     * @param videoUrl 视频URL
     * @param caption 视频说明文字
     */
    public void sendVideoWithCaptionByUrl(Long chatId, String videoUrl, String caption) {
        SendVideo sendVideo = new SendVideo();
        sendVideo.setChatId(chatId.toString());
        // 根据Telegram Bot API要求，即使是URL也需要使用InputFile包装
        sendVideo.setVideo(new InputFile(videoUrl));
        if (caption != null && !caption.isEmpty()) {
            sendVideo.setCaption(caption);
            sendVideo.setParseMode("HTML");
        }
        
        try {
            execute(sendVideo);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 发送字节数组视频和文字
     *
     * @param chatId  接收者聊天ID
     * @param videoBytes 视频字节数组
     * @param caption 视频说明文字
     */
    public void sendVideoWithCaptionFromBytes(Long chatId, byte[] videoBytes, String caption) {
        SendVideo sendVideo = new SendVideo();
        sendVideo.setChatId(chatId.toString());
        
        // 创建临时文件来发送视频
        try {
            File tempFile = File.createTempFile("temp_video_", ".mp4");
            tempFile.deleteOnExit();
            
            // 写入字节数组到临时文件
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(videoBytes);
            }
            
            sendVideo.setVideo(new InputFile(tempFile, tempFile.getName()));
            if (caption != null && !caption.isEmpty()) {
                sendVideo.setCaption(caption);
                sendVideo.setParseMode("HTML");
            }
            
            execute(sendVideo);
        } catch (TelegramApiException | java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Long botUserId;

    public Long getBotUserId() throws TelegramApiException {
        if (botUserId == null) {
            User me = getMe();
            botUserId = me.getId();
        }
        return botUserId;
    }

    /**
     * 获取会话信息（标题、类型等），chatId 支持数字ID或 @用户名
     */
    public Chat getChatInfo(String chatId) throws TelegramApiException {
        return execute(GetChat.builder().chatId(chatId).build());
    }

    /**
     * 获取成员数，需要机器人是会话管理员
     */
    public Integer getChatMemberCount(String chatId) throws TelegramApiException {
        return execute(GetChatMemberCount.builder().chatId(chatId).build());
    }

    /**
     * 查询指定成员在会话中的身份，用于判断机器人权限
     */
    public ChatMember getChatMember(String chatId, Long userId) throws TelegramApiException {
        return execute(GetChatMember.builder().chatId(chatId).userId(userId).build());
    }
}