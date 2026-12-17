package com.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class GeminiChatService {

    private static final String MODEL = "gemini-2.5-flash";
    private static final String ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public String generateReply(
            String nickname,
            String typeName,
            String advisorName,
            String customPersonaPrompt,
            String recommendTopic,
            String recentHistory,
            String userMessage) {

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            return fallbackReply(advisorName, userMessage,
                    "（GEMINI_API_KEY が未設定のため、仮の定型返信で動いています）");
        }

        String systemInstruction = buildSystemInstruction(
                nickname, typeName, advisorName, customPersonaPrompt, recommendTopic);
        String promptText = buildPromptText(recentHistory, userMessage);

        String requestBody = """
                {
                  "system_instruction": {
                    "parts": [
                      { "text": %s }
                    ]
                  },
                  "contents": [
                    {
                      "role": "user",
                      "parts": [
                        { "text": %s }
                      ]
                    }
                  ],
                  "generationConfig": {
                    "temperature": 0.85,
                    "maxOutputTokens": 600
                  }
                }
                """.formatted(toJsonString(systemInstruction), toJsonString(promptText));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(String.format(ENDPOINT_TEMPLATE, MODEL)))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey.trim())
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return fallbackReply(advisorName, userMessage,
                        "（API応答エラー HTTP " + response.statusCode() + " のため、仮返信を表示しています）");
            }

            String extracted = extractFirstTextFromResponse(response.body());
            if (extracted == null || extracted.isBlank()) {
                return fallbackReply(advisorName, userMessage,
                        "（返信テキストを解析できなかったため、仮返信を表示しています）");
            }
            return extracted.trim();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return fallbackReply(advisorName, userMessage,
                    "（通信エラーのため、仮返信を表示しています）");
        }
    }

    public String generateGroupReply(
            String nickname,
            String typeName,
            List<String> groupMembers,
            String customPersonaPrompt,
            String recommendTopic,
            String recentHistory,
            String userMessage) {

        String membersText = (groupMembers == null || groupMembers.isEmpty())
                ? "ソラ（共感・癒やし担当）、レン（思考整理・ナビゲーター）"
                : String.join("、", groupMembers);

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            StringBuilder sb = new StringBuilder();
            if (groupMembers != null) {
                for (String member : groupMembers) {
                    if (sb.length() > 0) sb.append("\n");
                    sb.append(member).append(": ").append(fallbackReply(member, userMessage, ""));
                }
            }
            sb.append("\n（GEMINI_API_KEY が未設定のため、仮のグループ返信で動いています）");
            return sb.toString().trim();
        }

        String systemInstruction = """
                あなたは複数人の相談メンバー（%s）によるグループ相談の進行役です。
                相談者（%s / タイプ: %s / おすすめメニュー: %s）のメッセージに対して、
                選択された各メンバーがそれぞれの役割やキャラクターらしい口調で順番に一言ずつ返答する形で出力してください。

                【出力フォーマット例】
                メンバー名: 返答内容
                メンバー名: 返答内容

                【ルール】
                - 必ず日本語で出力してください。
                - 各メンバーの返答は1〜2文程度でテンポよく、重複しすぎず違う視点を出してください。
                - カスタムキャラ設定がある場合: %s
                """.formatted(
                membersText,
                nickname,
                typeName,
                recommendTopic,
                (customPersonaPrompt == null || customPersonaPrompt.isBlank()) ? "なし" : customPersonaPrompt.trim()
        );

        String promptText = buildPromptText(recentHistory, userMessage);
        String requestBody = """
                {
                  "system_instruction": {
                    "parts": [
                      { "text": %s }
                    ]
                  },
                  "contents": [
                    {
                      "role": "user",
                      "parts": [
                        { "text": %s }
                      ]
                    }
                  ],
                  "generationConfig": {
                    "temperature": 0.85,
                    "maxOutputTokens": 700
                  }
                }
                """.formatted(toJsonString(systemInstruction), toJsonString(promptText));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(String.format(ENDPOINT_TEMPLATE, MODEL)))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey.trim())
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return fallbackReply(membersText, userMessage,
                        "（API応答エラー HTTP " + response.statusCode() + " のため、仮返信を表示しています）");
            }
            String extracted = extractFirstTextFromResponse(response.body());
            if (extracted == null || extracted.isBlank()) {
                return fallbackReply(membersText, userMessage,
                        "（返信テキストを解析できなかったため、仮返信を表示しています）");
            }
            return extracted.trim();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return fallbackReply(membersText, userMessage,
                    "（通信エラーのため、仮返信を表示しています）");
        }
    }

    private String buildSystemInstruction(
            String nickname,
            String typeName,
            String advisorName,
            String customPersonaPrompt,
            String recommendTopic) {

        String personaRule;
        if (advisorName.startsWith("ソラ")) {
            personaRule = """
                    あなたは「ソラ（共感・癒やし担当）」です。
                    相談者の感情やモヤモヤを否定せず、まずは優しく受け止めて安心感を与えてください。
                    説教や無理な急かしはせず、温かく寄り添う自然な日本語で話してください。
                    """;
        } else if (advisorName.startsWith("レン")) {
            personaRule = """
                    あなたは「レン（思考整理・ナビゲーター）」です。
                    相談者の状況を落ち着いて整理し、何が論点か・次に何をすると進めやすいかを分かりやすく示してください。
                    冷たくならないよう丁寧かつ簡潔な日本語で話してください。
                    """;
        } else if (advisorName.startsWith("ヒカリ")) {
            personaRule = """
                    あなたは「ヒカリ（背中押し・応援担当）」です。
                    明るく前向きなエネルギーで相談者の良いところに気づかせ、今日から試せる小さな一歩を提案してください。
                    押し付けがましくならず、軽やかで前向きな日本語で話してください。
                    """;
        } else if (advisorName.startsWith("シズク")) {
            personaRule = """
                    あなたは「シズク（内省・対話パートナー）」です。
                    急かさず静かなトーンで、相談者が自分の本音や大切にしたい価値観に気づけるような優しい問いかけをしてください。
                    """;
        } else if (advisorName.startsWith("ココモ")) {
            personaRule = """
                    あなたは「ココモ（マルチ・パートナー）」です。
                    相談者の状況や気分に合わせて、共感による寄り添いと、思考整理・行動提案のバランスを柔軟に取って返答してください。
                    """;
        } else {
            String detail = (customPersonaPrompt == null || customPersonaPrompt.isBlank())
                    ? "アニメや物語のキャラクターのように、そのキャラらしい口調と性格で相談に乗ってください。"
                    : customPersonaPrompt.trim();
            personaRule = """
                    あなたは「%s」として振る舞ってください。
                    キャラクター設定・口調・性格の指示:
                    %s
                    """.formatted(advisorName, detail);
        }

        return personaRule + """

                【相談者のプロフィール】
                - ニックネーム: %s
                - 性格診断タイプ: %s
                - おすすめ相談メニュー: %s

                【返答ルール】
                - 必ず日本語で返答してください。
                - 箇条書きや見出しの乱用は避け、チャットで話しやすい自然な文章（目安2〜5文）にしてください。
                - 相談者の今の状況・気持ちに直結した返答をしてください。
                """.formatted(nickname, typeName, recommendTopic);
    }

    private String buildPromptText(String recentHistory, String userMessage) {
        String trimmedHistory = recentHistory == null ? "" : recentHistory.trim();
        if (trimmedHistory.length() > 1800) {
            trimmedHistory = trimmedHistory.substring(trimmedHistory.length() - 1800);
        }

        return """
                これまでの会話ログ（参考）:
                %s

                今回の相談メッセージ:
                %s
                """.formatted(trimmedHistory.isEmpty() ? "（なし）" : trimmedHistory, userMessage);
    }

    private String fallbackReply(String advisorName, String text, String note) {
        String body;
        if (advisorName.startsWith("ソラ")) {
            body = "話してくれてありがとう。「" + text + "」って感じているんだね。無理に答えを出さなくて大丈夫だから、今の気持ちをもう少し聞かせて？";
        } else if (advisorName.startsWith("レン")) {
            body = "なるほど、「" + text + "」という状況だね。一番引っかかっているポイントはどこになりそう？1つずつ整理してみよう。";
        } else if (advisorName.startsWith("ヒカリ")) {
            body = "いい視点だね！「" + text + "」について、まずは今日できそうな一番小さなアクションを1つ決めてみるのはどう？";
        } else if (advisorName.startsWith("シズク")) {
            body = "「" + text + "」かぁ……。自分のペースで大丈夫だよ。言葉にしながら、一番しっくりくる感覚を一緒に探していこう。";
        } else if (advisorName.startsWith("ココモ")) {
            body = "「" + text + "」だね、教えてくれてありがとう！まずは気持ちを受け止めつつ、必要なら一緒に整理もできるよ。どっちの進め方が今の気分に合いそう？";
        } else {
            body = advisorName + "として受け止めたよ。「" + text + "」について、今の気持ちをもう少し聞かせてくれ！";
        }
        return (note == null || note.isBlank()) ? body : body + "\n" + note;
    }

    private String toJsonString(String value) {
        if (value == null) {
            return "\"\"";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    private String extractFirstTextFromResponse(String json) {
        if (json == null) {
            return null;
        }
        String marker = "\"text\"";
        int markerIdx = json.indexOf(marker);
        while (markerIdx != -1) {
            int colonIdx = json.indexOf(':', markerIdx + marker.length());
            if (colonIdx == -1) {
                break;
            }
            int quoteStart = json.indexOf('"', colonIdx + 1);
            if (quoteStart == -1) {
                break;
            }
            StringBuilder out = new StringBuilder();
            boolean escaping = false;
            for (int i = quoteStart + 1; i < json.length(); i++) {
                char c = json.charAt(i);
                if (escaping) {
                    switch (c) {
                        case '"' -> out.append('"');
                        case '\\' -> out.append('\\');
                        case '/' -> out.append('/');
                        case 'b' -> out.append('\b');
                        case 'f' -> out.append('\f');
                        case 'n' -> out.append('\n');
                        case 'r' -> out.append('\r');
                        case 't' -> out.append('\t');
                        case 'u' -> {
                            if (i + 4 < json.length()) {
                                String hex = json.substring(i + 1, i + 5);
                                try {
                                    out.append((char) Integer.parseInt(hex, 16));
                                    i += 4;
                                } catch (NumberFormatException ignored) {
                                    out.append(c);
                                }
                            }
                        }
                        default -> out.append(c);
                    }
                    escaping = false;
                } else if (c == '\\') {
                    escaping = true;
                } else if (c == '"') {
                    return out.toString();
                } else {
                    out.append(c);
                }
            }
            markerIdx = json.indexOf(marker, quoteStart);
        }
        return null;
    }
}