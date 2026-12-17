package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

public class AccountStore {

    public record CustomAdvisor(
            String name,
            String personaPrompt
    ) {
        public boolean isValid() {
            return name != null && !name.isBlank();
        }
    }

    public record AccountProfile(
            String nickname,
            String typeName,
            String advisorName,
            String recommendTopic,
            String themeClass,
            CustomAdvisor customAdvisor
    ) {
        public AccountProfile(
                String nickname,
                String typeName,
                String advisorName,
                String recommendTopic,
                String themeClass
        ) {
            this(nickname, typeName, advisorName, recommendTopic, themeClass, null);
        }

        public static AccountProfile newUnfinished(String nickname) {
            return new AccountProfile(
                    nickname,
                    "未診断",
                    "ソラ（共感・癒やし担当）",
                    "まずは今の気持ちをそのまま吐き出す",
                    "theme-calm",
                    null
            );
        }

        public boolean hasDiagnosed() {
            return typeName != null && !typeName.isBlank() && !"未診断".equals(typeName);
        }
    }

    private static final Path BASE_DIR =
            Paths.get(System.getProperty("user.home"), ".kokomo");
    private static final Path STORE_PATH =
            BASE_DIR.resolve("accounts.properties");
    private static final Path CHATS_DIR =
            BASE_DIR.resolve("chats");

    public List<String> listNicknames() {
        Properties props = loadProperties();
        List<String> names = new ArrayList<>();
        for (String key : props.stringPropertyNames()) {
            if (key.endsWith(".advisor")) {
                names.add(key.substring(0, key.length() - ".advisor".length()));
            }
        }
        Collections.sort(names);
        return names;
    }

    public AccountProfile findByNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return null;
        }
        Properties props = loadProperties();
        if (!props.containsKey(nickname + ".advisor")) {
            return null;
        }

        String customName = props.getProperty(nickname + ".customAdvisorName", "").trim();
        String customPrompt = props.getProperty(nickname + ".customAdvisorPrompt", "").trim();
        CustomAdvisor customAdvisor = customName.isBlank()
                ? null
                : new CustomAdvisor(customName, customPrompt);

        return new AccountProfile(
                nickname,
                props.getProperty(nickname + ".type", "未診断"),
                props.getProperty(nickname + ".advisor", "ソラ（共感・癒やし担当）"),
                props.getProperty(nickname + ".topic", "まずは今の気持ちをそのまま吐き出す"),
                props.getProperty(nickname + ".theme", "theme-calm"),
                customAdvisor
        );
    }

    public void save(AccountProfile profile) {
        Properties props = loadProperties();
        String prefix = profile.nickname() + ".";
        props.setProperty(prefix + "type", safe(profile.typeName()));
        props.setProperty(prefix + "advisor", safe(profile.advisorName()));
        props.setProperty(prefix + "topic", safe(profile.recommendTopic()));
        props.setProperty(prefix + "theme", safe(profile.themeClass()));

        if (profile.customAdvisor() != null && profile.customAdvisor().isValid()) {
            props.setProperty(prefix + "customAdvisorName", profile.customAdvisor().name().trim());
            props.setProperty(prefix + "customAdvisorPrompt", safe(profile.customAdvisor().personaPrompt()).trim());
        }

        try {
            Files.createDirectories(BASE_DIR);
            try (OutputStream out = Files.newOutputStream(STORE_PATH)) {
                props.store(out, "Kokomo Account Profiles");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean deleteByNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return false;
        }
        Properties props = loadProperties();
        String prefix = nickname + ".";
        boolean removedAny = props.keySet().removeIf(k -> k.toString().startsWith(prefix));

        try {
            if (removedAny) {
                Files.createDirectories(BASE_DIR);
                try (OutputStream out = Files.newOutputStream(STORE_PATH)) {
                    props.store(out, "Kokomo Account Profiles");
                }
            }
            Path chatFile = chatFilePath(nickname);
            if (Files.exists(chatFile)) {
                Files.delete(chatFile);
                removedAny = true;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        return removedAny;
    }

    public String loadChatHistory(String nickname) {
        Path chatFile = chatFilePath(nickname);
        if (!Files.exists(chatFile)) {
            return "";
        }
        try {
            return Files.readString(chatFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    public void saveChatHistory(String nickname, String historyText) {
        try {
            Files.createDirectories(CHATS_DIR);
            Files.writeString(
                    chatFilePath(nickname),
                    safe(historyText),
                    StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Path chatFilePath(String nickname) {
        String safeFileName = Integer.toHexString(nickname.hashCode()) + ".txt";
        return CHATS_DIR.resolve(safeFileName);
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        if (!Files.exists(STORE_PATH)) {
            return props;
        }
        try (InputStream in = Files.newInputStream(STORE_PATH)) {
            props.load(in);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return props;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}