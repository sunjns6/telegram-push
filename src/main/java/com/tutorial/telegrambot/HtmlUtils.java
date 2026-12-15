package com.tutorial.telegrambot;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class HtmlUtils {
    
    /**
     * 清理HTML内容，保留基本格式
     */
    public static String cleanHtml(String html) {
        // 允许基本的文本格式化标签
        Safelist safelist = new Safelist()
            .addTags("b", "strong", "i", "em", "u", "br", "p", "a")
            .addAttributes("a", "href");
        
        return Jsoup.clean(html, safelist);
    }
    
    /**
     * 将HTML转换为Telegram HTML解析模式（parse_mode=HTML）支持的内容，
     * 保留粗体、斜体、下划线、删除线、链接、代码等格式，块级标签转为换行
     */
    public static String convertForTelegramHtml(String html) {
        if (html == null) {
            return null;
        }
        String prepared = html
            .replaceAll("(?i)<br\\s*/?>", "\n")                // 换行
            .replaceAll("(?i)<img[^>]*>", "[图片]")            // 图片占位符
            .replaceAll("(?i)<(h[1-6])[^>]*>", "\n<b>")        // 标题转为加粗行
            .replaceAll("(?i)</h[1-6]>", "</b>")
            .replaceAll("(?i)<(pre|blockquote)\\b[^>]*>", "\n<$1>")  // 代码块/引用块保留标签
            .replaceAll("(?i)</p>|</div>|</ul>|</ol>", "")
            .replaceAll("(?i)<p(\\s[^>]*)?>|<div[^>]*>|<ul[^>]*>|<ol[^>]*>", "\n")
            .replaceAll("(?i)<li[^>]*>", "\n• ");

        Safelist safelist = Safelist.none()
            .addTags("b", "strong", "i", "em", "u", "s", "a", "code", "pre", "blockquote")
            .addAttributes("a", "href");

        // 关闭prettyPrint，否则换行符会被折叠为空格
        String cleaned = Jsoup.clean(prepared, "", safelist,
                new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false))
            .replace('\u00a0', ' ')
            .trim();
        return cleaned.replaceAll("\\n{3,}", "\n\n");
    }
    
    /**
     * 提取HTML中的图片URL
     */
    public static List<String> extractImageUrls(String html) {
        // 更宽容的正则表达式，处理可能的属性顺序变化和空白符
        Pattern imgPattern = Pattern.compile("<img[^>]*?\\s+src\\s*=\\s*[\"']([^\"']*)[\"'][^>]*>", Pattern.CASE_INSENSITIVE);
        Matcher imgMatcher = imgPattern.matcher(html);
        List<String> imageUrls = new ArrayList<>();
            
        while (imgMatcher.find()) {
            String url = imgMatcher.group(1);
            if (url != null && !url.isEmpty()) {
                imageUrls.add(url);
            }
        }
            
        return imageUrls;
    }
    
    /**
     * 提取HTML中的视频URL
     */
    public static List<String> extractVideoUrls(String html) {
        List<String> videoUrls = new ArrayList<>();
        
        // 匹配video标签的src属性，更宽容地处理标签内的属性顺序
        String videoRegex = "<video[^>]*?\\s+src\\s*=\\s*[\"']([^\"']*)[\"'][^>]*>";
        Pattern videoPattern = Pattern.compile(videoRegex, Pattern.CASE_INSENSITIVE);
        Matcher videoMatcher = videoPattern.matcher(html);
        
        while (videoMatcher.find()) {
            String videoUrl = videoMatcher.group(1);
            if (videoUrl != null && !videoUrl.isEmpty()) {
                videoUrls.add(videoUrl);
            }
        }
        
        // 匹配iframe标签的src属性，更宽容地处理标签内的属性顺序
        String iframeRegex = "<iframe[^>]*?\\s+src\\s*=\\s*[\"']([^\"']*)[\"'][^>]*>";
        Pattern iframePattern = Pattern.compile(iframeRegex, Pattern.CASE_INSENSITIVE);
        Matcher iframeMatcher = iframePattern.matcher(html);
        
        while (iframeMatcher.find()) {
            String iframeUrl = iframeMatcher.group(1);
            if (iframeUrl != null && !iframeUrl.isEmpty()) {
                videoUrls.add(iframeUrl);
            }
        }
        
        return videoUrls;
    }
}